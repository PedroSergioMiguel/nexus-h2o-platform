import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Plugin, PluginService } from '../plugin.service';

@Component({
  selector: 'app-plugin-management',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './plugin-management.component.html',
  styleUrls: ['./plugin-management.css']
})
export class PluginManagementComponent implements OnInit {

  plugins: Plugin[] = [];

  constructor(private pluginService: PluginService) { }

  ngOnInit(): void {
    this.loadPlugins();
  }

  loadPlugins(): void {
    this.pluginService.getPlugins().subscribe(plugins => {
      this.plugins = plugins;
    });
  }

  onFileSelected(event: any): void {
    const file: File = event.target.files[0];
    if (file) {
      this.pluginService.uploadPlugin(file).subscribe(() => {
        this.loadPlugins();
      });
    }
  }

  install(pluginId: string): void {
    this.pluginService.installPlugin(pluginId).subscribe(() => {
      this.loadPlugins();
    });
  }

  uninstall(pluginId: string): void {
    this.pluginService.uninstallPlugin(pluginId).subscribe(() => {
      this.loadPlugins();
    });
  }
}
