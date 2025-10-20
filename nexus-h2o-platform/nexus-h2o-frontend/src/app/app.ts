import { Component, OnInit } from '@angular/core';
import { RouterModule, RouterOutlet } from '@angular/router';
import { CommonModule } from '@angular/common';
import { PluginService } from './plugin.service';
import { DynamicModuleLoaderService } from './dynamic-module-loader.service';
@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, CommonModule, RouterModule],
  templateUrl: './app.html',
  styleUrls: ['./app.css']
})
export class AppComponent implements OnInit {
  title = 'nexus-h2o-frontend-app';
  menuItems: any[] = [];

  constructor(
    private pluginService: PluginService,
    private moduleLoader: DynamicModuleLoaderService
  ) {}

  ngOnInit() {
    this.pluginService.getPlugins().subscribe(plugins => {
      plugins.forEach(plugin => {
        if (plugin.enabled) {
          this.menuItems.push({
            label: plugin.name,
            routerLink: `/plugins/${plugin.id}`
          });
          this.moduleLoader.loadModule(`/api/plugins/${plugin.id}/frontend`, `${plugin.name}Module`);
        }
      });
    });
  }
}
