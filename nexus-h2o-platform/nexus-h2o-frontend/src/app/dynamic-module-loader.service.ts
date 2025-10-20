import { Injectable, Compiler, Injector } from '@angular/core';
import { Router } from '@angular/router';

@Injectable({
  providedIn: 'root'
})
export class DynamicModuleLoaderService {

  constructor(
    private compiler: Compiler,
    private injector: Injector,
    private router: Router
  ) { }

  loadModule(url: string, moduleName: string): Promise<any> {
    return fetch(url)
      .then(response => response.text())
      .then(source => {
        const exports: { [key: string]: any } = {};
        const module = { exports };
        const fun = new Function('module', 'exports', source);
        fun(module, exports);
        return this.compiler.compileModuleAndAllComponentsAsync(module.exports[moduleName]);
      })
      .then(factory => {
        const moduleRef = factory.ngModuleFactory.create(this.injector);
        const routes = moduleRef.injector.get('routes');
        this.router.config.unshift(...routes);
        return moduleRef;
      });
  }
}
