import { Routes } from '@angular/router';
import { PluginManagementComponent } from './plugin-management/plugin-management.component';

export const routes: Routes = [
    { path: 'plugins', component: PluginManagementComponent },
    { path: '', redirectTo: '/plugins', pathMatch: 'full' }
];
