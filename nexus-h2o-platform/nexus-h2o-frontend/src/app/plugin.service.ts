import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface Plugin {
  id: string;
  name: string;
  version: string;
  enabled: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class PluginService {

  private apiUrl = '/api/plugins';

  constructor(private http: HttpClient) { }

  uploadPlugin(file: File): Observable<void> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<void>(`${this.apiUrl}/upload`, formData);
  }

  getPlugins(): Observable<Plugin[]> {
    return this.http.get<Plugin[]>(this.apiUrl);
  }

  installPlugin(pluginId: string): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/${pluginId}/install`, {});
  }

  uninstallPlugin(pluginId: string): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/${pluginId}/uninstall`, {});
  }
}
