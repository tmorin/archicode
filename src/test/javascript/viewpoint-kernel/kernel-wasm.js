'use strict';
// The kernel's WebAssembly as `npm run kernel:build` writes it: the file the node tests instantiate.
const fs = require('node:fs');
const path = require('node:path');

const KERNEL_WASM = path.resolve(__dirname, '../../../../target/kernel/viewpoint_kernel.wasm');

/** The bytes of the kernel, or one line of advice when it was not built. */
function readKernelWasm() {
  if (!fs.existsSync(KERNEL_WASM)) {
    throw new Error('the kernel is missing: target/kernel/viewpoint_kernel.wasm (run npm run kernel:build)');
  }
  return fs.readFileSync(KERNEL_WASM);
}

/**
 * The module of the file beside the page, instantiated as the page does, with the entries the tests call. `call(name, input)` is the protocol itself (the answer as text; `input` is
 * a Buffer, a string or a value to stringify) and `json(name, input)` its parsed answer. `compute`, `compare` (with `on_one_chain: true` unless the input says otherwise: one
 * plateau is the past of the other) and `apply` (`apply_patches`) and `facet` (`apply_facet`) answer parsed; `raw` (`compare`), `rawCompute` and `rawApply` answer text.
 */
async function loadEmbeddedKernel() {
  const bytes = readKernelWasm();
  const { instance } = await WebAssembly.instantiate(bytes, {});
  const x = instance.exports;
  const call = (name, input) => {
    const data = Buffer.isBuffer(input)
      ? input
      : Buffer.from(typeof input === 'string' ? input : JSON.stringify(input), 'utf8');
    const ptr = x.alloc(data.length);
    new Uint8Array(x.memory.buffer, ptr, data.length).set(data);
    const length = x[name](ptr, data.length);
    const text = Buffer.from(new Uint8Array(x.memory.buffer, x.result_ptr(), length)).toString('utf8');
    x.dealloc(ptr, data.length);
    return text;
  };
  const json = (name, input) => JSON.parse(call(name, input));
  return {
    bytes,
    exports: x,
    call,
    json,
    raw: (input) => call('compare', input),
    rawCompute: (input) => call('compute', input),
    rawApply: (input) => call('apply_patches', input),
    compare: (input) => json('compare', Object.assign({ on_one_chain: true }, input)),
    compute: (input) => json('compute', input),
    apply: (input) => json('apply_patches', input),
    facet: (input) => json('apply_facet', input)
  };
}

module.exports = { KERNEL_WASM, readKernelWasm, loadEmbeddedKernel };
