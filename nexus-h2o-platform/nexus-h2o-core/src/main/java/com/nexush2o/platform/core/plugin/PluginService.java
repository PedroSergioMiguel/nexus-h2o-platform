package com.nexush2o.platform.core.plugin;

import com.nexush2o.platform.core.plugin.model.Plugin;
import com.nexush2o.platform.core.plugin.model.PluginRepository;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.GenericBeanDefinition;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.jar.JarFile;

@Service
public class PluginService {

    private final PluginRepository pluginRepository;
    private final ApplicationContext applicationContext;
    private final Path pluginDir = Paths.get("plugins");

    public PluginService(PluginRepository pluginRepository, ApplicationContext applicationContext) {
        this.pluginRepository = pluginRepository;
        this.applicationContext = applicationContext;
        if (!Files.exists(pluginDir)) {
            try {
                Files.createDirectories(pluginDir);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public void uploadPlugin(MultipartFile file) throws IOException {
        Path path = pluginDir.resolve(file.getOriginalFilename());
        Files.copy(file.getInputStream(), path);
    }

    public List<Plugin> listPlugins() {
        return pluginRepository.findAll();
    }

    public void installPlugin(String pluginId) {
        Plugin plugin = pluginRepository.findById(pluginId).orElseThrow();
        try {
            registerPluginBeans(new File(plugin.getFilePath()));
            plugin.setEnabled(true);
            pluginRepository.save(plugin);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void uninstallPlugin(String pluginId) {
        // This is a simplified implementation. A real implementation would need
        // to properly unregister beans from the Spring context.
        Plugin plugin = pluginRepository.findById(pluginId).orElseThrow();
        plugin.setEnabled(false);
        pluginRepository.save(plugin);
    }

    public Resource getPluginFrontendResource(String pluginId) {
        Plugin plugin = pluginRepository.findById(pluginId).orElseThrow();
        try {
            File jarFile = new File(plugin.getFilePath());
            URL url = new URL("jar:" + jarFile.toURI().toURL() + "!/static/main.js");
            return new UrlResource(url);
        } catch (MalformedURLException e) {
            throw new RuntimeException(e);
        }
    }

    private void registerPluginBeans(File jarFile) throws Exception {
        PluginClassLoader classLoader = new PluginClassLoader(new URL[]{jarFile.toURI().toURL()}, getClass().getClassLoader());
        JarFile jar = new JarFile(jarFile);
        jar.stream().forEach(jarEntry -> {
            if (jarEntry.getName().endsWith(".class")) {
                String className = jarEntry.getName().replace("/", ".").replace(".class", "");
                try {
                    Class<?> clazz = classLoader.loadClass(className);
                    if (clazz.isAnnotationPresent(Service.class) || clazz.isAnnotationPresent(org.springframework.web.bind.annotation.RestController.class)) {
                        registerBean(clazz);
                    }
                } catch (ClassNotFoundException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private void registerBean(Class<?> clazz) {
        ConfigurableApplicationContext configurableApplicationContext = (ConfigurableApplicationContext) applicationContext;
        BeanDefinitionRegistry registry = (BeanDefinitionRegistry) configurableApplicationContext.getBeanFactory();

        GenericBeanDefinition beanDefinition = new GenericBeanDefinition();
        beanDefinition.setBeanClass(clazz);
        beanDefinition.setAutowireCandidate(true);

        registry.registerBeanDefinition(clazz.getName(), beanDefinition);
    }
}
