import fs from 'node:fs';
import path from 'node:path';
import crypto from 'node:crypto';

const { installDependencies, readFixture } = await import(process.env.JWEBMP_BROWSER_HARNESS);

/**
 * rxjs 7's ES modules import each other without file extensions ("./internal/Observable"), which a browser cannot resolve
 * from a static file server (bundlers and Node's resolver add the extension). This maps every extensionless rxjs module path
 * onto the real file, so the genuine unmodified package is served.
 */
export function rxjsRoutes(pluginDir, name) {
  const nm = installDependencies(readFixture(pluginDir, name).deps);
  const root = path.join(nm, 'rxjs', 'dist', 'esm');
  const routes = {};
  const serve = (file) => (req, res) => { res.writeHead(200, { 'content-type': 'text/javascript' }); fs.createReadStream(file).pipe(res); return true; };
  (function walk(dir) {
    for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
      const full = path.join(dir, entry.name);
      if (entry.isDirectory()) { walk(full); continue; }
      if (!entry.name.endsWith('.js')) continue;
      const rel = path.relative(root, full).split(path.sep).join('/');
      const base = '/node_modules/rxjs/dist/esm/' + rel.slice(0, -3);
      routes[base] = serve(full);                                     // ./internal/Observable
      if (entry.name === 'index.js') routes[base.slice(0, -'/index'.length)] = serve(full); // ./operators
    }
  })(root);
  return routes;
}
