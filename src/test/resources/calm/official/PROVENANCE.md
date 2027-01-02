# The official CALM architecture and timeline examples

These files are copied, unchanged, from the official repository of CALM. They are the work of others: do not edit them.

- Repository: https://github.com/finos/architecture-as-code
- Commit: `29d6e17086ecd98952d7cc9c879a38c00d78a57f`
- Licence: Apache-2.0. The `LICENSE` and `NOTICE` files of that commit are beside this one.

Each document is at the path it has in the repository.

## What is copied

The architectures and the timelines of the repository that are published as examples.

An architecture: each `.json` file of the repository that has a top-level `nodes` list, lies under no folder named `test`,
`tests`, `test_fixtures`, `test-fixtures`, `fixtures` or `__fixtures__`, and is a CALM 1.4 document: with the `$schema` of
CALM 1.4, the official tool reports no `json-schema` error on it.

A timeline: each `.json` file of the repository that has a top-level `moments` list, lies under none of these folders, and
is a CALM 1.4 document: with the timeline `$schema` of CALM 1.4, the official tool reports no `json-schema` error on it.

## What is left out, and why

- `shared/spectral-examples/bad-rest-api.json` and `shared/src/spectral/examples/bad-rest-api.json`: their nodes have no
  `unique-id`, which CALM 1.4 requires.
- `conferences/osff-ln-2025/workshop/architecture/conference-secure-signup-amended.arch.json`: the CALM 1.4 schema refuses its
  flows: one holds `$schema` and `$id`, which a CALM 1.4 flow does not allow. It is not a CALM 1.4 document.
- The files under the folders of tests and fixtures named above, their timelines included: they are made to test the tools,
  not published as examples.
- The draft timeline schema and the timeline extracts written in documentation pages: they are not documents published as
  examples.
- The patterns, control requirements and flow files, those that an example names included: only architectures and timelines
  are imported.

## The files

Each line is the git blob id of a file and its path in the repository.

```text
f24de98ce747e0ad8264491113b12444772b0f6b LICENSE
87d9b875cd71e821a51c9cfd6b3bbc97e78d92de NOTICE
7567b67592fa1b2ec2abcd42a0389b32964dba42 calm-plugins/vscode/sample.calm.json
9b1bf090d0d9354aac1ff54179dbf5fdc3f9238d calm/architecture/calm-1.json
973b65bfddedee13f6e5de1304e75f636fcd731d calm/architecture/calm-2.json
710feb0dc87a767b71d704cc980901cda20df095 calm/architecture/calm-3.json
d158ae7ae07a84b404b5ba53db6447be197eb647 calm/architecture/calm-4.json
dd2d64da7929d24b371ac0372ffb07dc616253d8 calm/architecture/calm-5.architecture.json
957b4f84cbb0c1b8bd7ed0c3a9d310ae02073d87 calm/architecture/calm-hub-5-detail.architecture.json
7180e4af4852964ed544ce3c4d02cb4283325093 calm/architecture/calm-hub-detail.architecture.json
00ec9947ac27ebdb65a870bf3ea6884975941955 calm/architecture/calm.timeline.json
e6f85a11ef842448f8df68a3aa48b5d1c257296f conferences/osff-ln-2025/workshop/architecture/conference-signup.arch.json
193fadef0222a4130e62cd75e1fecce6cc087208 conferences/qcon/scenario1/calm/trades-api-and-mcp.architecture.json
a1292f4f61ff903c277e81c1939f73abdffc9af6 conferences/qcon/scenario1/calm/trades-api.architecture.json
c564177c3b5eae4a759db7130b0ba902cf3686b3 conferences/qcon/scenario2/calm/trades-api-and-mcp.architecture.json
a1292f4f61ff903c277e81c1939f73abdffc9af6 conferences/qcon/scenario2/calm/trades-api.architecture.json
8fc35c2d2834f0b2139caf84fc0e422b8a4b8625 conferences/qcon/scenario3/calm/qcon.architecture.json
03d07b94472d01a0311f0bdc23bceed35ae69589 conferences/qcon/scenario3/calm/trades-api-and-mcp-conforming.architecture.json
a2363dff2737a58a75f187f72766cfa51d1e6075 conferences/qcon/scenario3/calm/trades-api-and-mcp-non-conforming.architecture.json
71ca72e798082a359a07e05f86e57d494036d4bb conferences/qcon/scenario3/calm/trades-api.architecture.json
09bb896dce6ad6c91f7292c6a46ad6b259d7787b conferences/qcon/scenario4/calm/trades-api-and-mcp-conforming.architecture.json
0abd5072e50730536fab518744daef9281aebede docs/docs/tutorials/beginner/architectures/ecommerce-platform.calm.json
84381ae2f22f42011a6c5214af31be9064bc339d docs/docs/tutorials/intermediate/architectures/ecommerce-platform-flows.calm.json
f0accd3f8b80a01841deffa9aa095c474e8e428d docs/docs/working-with-calm/architectures/calm-platform.calm.json
bfd9a2f357f6625a9929eb8dbf26f3e1fc6dc1de docs/docs/working-with-calm/architectures/calm-tools.calm.json
211b75fcbcd0c95cf1988b81536c7ae7aa4c40c1 docs/docs/working-with-calm/architectures/directurl-auth-plugin.calm.json
6e3ea7c652156cc5f1d27714d070b95537ff9f2a docs/docs/working-with-calm/architectures/illustrative-example.calm.json
ef7dc8b7d802dca9b6c6d54ecb7b0d50679b3597 docs/static/calm-discovered-artifacts/claude-discovered-calm-architecture.json
94642e59f34539f5a2bf7079ef758ab34a8d6c7f docs/static/calm-discovered-artifacts/codex-discovered-calm-architecture.json
c5675f2409568f419e1a0dc45a1b23423a901e7e docs/static/calm-discovered-artifacts/copilot-discovered-calm-architecture.json
fef3b983876cd20a9144ab5e21c022d6840f9f23 docs/static/calm-discovered-artifacts/kiro-discovered-calm-architecture.json
e6958a11bdd7080588536075ebc86eed1cb667c0 docs/static/calm-discovered-artifacts/refined-discovered-calm-architecture.json
216d49c3a74c527ad59dff26161640bab932895f docs/static/calm-example/trading-system.architecture.json
f23c13cf65c5d03aed21b4abec53596bdca0750f examples/fluxnova/fluxnova-ai-agent.architecture.json
6e188228a677642887ad3c42c45cae77c4cbcd3a examples/fluxnova/fluxnova-flash-risk.architecture.json
d1477f8635b9cc5803adb5bab295b5dda1734097 examples/fluxnova/fluxnova-kyc-onboarding.architecture.json
0d10d9c6f922042b82d2a56ca9c7933d81f22c84 examples/fluxnova/fluxnova-microservices.architecture.json
eaf2ee709f0414ba8f0a857b22250fbe0ec2eb6d examples/fluxnova/fluxnova-platform.architecture.json
f1b7c1af2c054ed9bd151da1f9da9ca119a73114 examples/fluxnova/fluxnova-settlement.architecture.json
```
