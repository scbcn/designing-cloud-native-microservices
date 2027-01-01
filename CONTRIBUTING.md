# Workshop changes

Run `./package.sh` with Java 25. Open slides/index.html, follow both links and check the timing. For Terraform changes run `terraform fmt -check` and `terraform init -backend=false && terraform validate` in terraform/. Keep account credentials, plans, bundles and state out of Git.

Publish only the contents of slides/ at the root of gh-pages. Keep the kata instructions linked from the second deck in sync.

## Initial Pages publication from this checkout

The local workshop-series branch contains the source. The local gh-pages branch contains only the static presentation site. Confirm origin is scbcn/designing-cloud-native-microservices, then publish with an authenticated Git client.

```bash
git remote get-url origin
git push origin workshop-series gh-pages
```

In repository Settings → Pages choose Deploy from a branch, gh-pages, / (root). Verify both decks from the published menu. For subsequent changes, update the static branch from the committed slides directory with `git subtree push --prefix slides origin gh-pages` only if its history is compatible, or copy the four slide files into a gh-pages worktree and commit there.
