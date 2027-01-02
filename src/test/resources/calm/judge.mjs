// The official CALM tool kept in one process, since loading it takes longer than judging a document. Each line in is
// {cwd, args}, each line out {exit, output}. It loads nothing from the network, so a judgement is the same everywhere.
import { createRequire } from 'node:module';
import { Socket } from 'node:net';
import path from 'node:path';
import readline from 'node:readline';

const index = path.resolve(process.argv[2]);
const require = createRequire(index);
const { program } = require('commander');
const reply = process.stdout.write.bind(process.stdout);
let output = '';
let isLoaded = false;

for (const stream of [process.stdout, process.stderr]) {
  stream.write = (text, encoding, done) => {
    output += text;
    (typeof encoding === 'function' ? encoding : done)?.();
    return true;
  };
}
Socket.prototype.connect = function () {
  return this.destroy(new Error('no network for the official tool in the tests'));
};

/** Runs the tool as its command line does; it reads its arguments itself the first time, when it is loaded. */
function judge({ cwd, args }) {
  return new Promise((resolve) => {
    output = '';
    process.chdir(cwd);
    process.exit = (code) => resolve(code ?? 0);
    process.argv = ['node', index, ...args];
    if (isLoaded) {
      program.parseAsync(process.argv).then(
        () => resolve(0),
        (error) => {
          output += error;
          resolve(1);
        }
      );
    } else {
      isLoaded = true;
      require(index);
    }
  });
}

for await (const line of readline.createInterface({ input: process.stdin })) {
  const exit = await judge(JSON.parse(line));
  reply(JSON.stringify({ exit, output }) + '\n');
}
