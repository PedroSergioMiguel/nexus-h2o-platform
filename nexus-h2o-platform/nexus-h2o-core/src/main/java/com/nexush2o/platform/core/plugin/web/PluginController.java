package com.nexush2o.platform.core.plugin.web;

import com.nexush2o.platform.core.plugin.PluginService;
import com.nexush2o.platform.core.plugin.model.Plugin;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/plugins")
public class PluginController {

    private final PluginService pluginService;

    public PluginController(PluginService pluginService) {
        this.pluginService = pluginService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Void> uploadPlugin(@RequestParam("file") MultipartFile file) throws IOException {
        pluginService.uploadPlugin(file);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<List<Plugin>> listPlugins() {
        return ResponseEntity.ok(pluginService.listPlugins());
    }

    @PostMapping("/{pluginId}/install")
    public ResponseEntity<Void> installPlugin(@PathVariable String pluginId) {
        pluginService.installPlugin(pluginId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{pluginId}/uninstall")
    public ResponseEntity<Void> uninstallPlugin(@PathVariable String pluginId) {
        pluginService.uninstallPlugin(pluginId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{pluginId}/frontend")
    public ResponseEntity<Resource> getPluginFrontend(@PathVariable String pluginId) {
        Resource resource = pluginService.getPluginFrontendResource(pluginId);
        return ResponseEntity.ok(resource);
    }
}
