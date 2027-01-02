# Contributing to the café

Read [the brief](docs/business-requirements.md) and try the relevant [learning path](docs/README.md). Preserve earlier examples in [the archive](docs/reference/original-workshop/README.md) with provenance. Keep live instructions aligned with the running implementation.

Run `python3 local/check_docs.py`. With Node 22 and Chrome installed, run the following in Bash.

```bash
preview=$(mktemp -d)
npm install --prefix "$preview" --ignore-scripts playwright-core@1.56.1 mermaid@11.12.2
NODE_PATH="$preview/node_modules" node local/check_slides.cjs
```

Open [the slide menu](slides/index.html), check the shared introduction, agenda links and C4 diagrams. Keep links from the static site pinned to a published revision containing the guides. Publish only the contents of slides/ at the root of gh-pages.

Run `./package.sh` and `bash local/smoke.sh` with [the local tools](docs/hands-on/local-development.md). For infrastructure changes, run `terraform -chdir=terraform fmt -check`, then use [the full disposable Floci test](docs/hands-on/integration-testing.md). Keep credentials, state, plans and bundles out of Git. Open a PR against main in the Software Crafters Barcelona fork.
