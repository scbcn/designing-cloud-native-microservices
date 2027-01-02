"""Check links from current guides. Keep historical sources verbatim."""
import re
from pathlib import Path
from urllib.parse import unquote, urlsplit

pages = [Path("README.md"), Path("CONTRIBUTING.md")]
pages.extend(p for p in Path("docs").rglob("*.md")
             if "original" not in p.parts and p.name != "Coffeeshop-requirements-en.md")
count = 0
for page in pages:
    body = re.sub(r"```.*?```", "", page.read_text(), flags=re.S)
    for link in re.findall(r"\]\(([^)]+)\)", body):
        url = urlsplit(link)
        if url.scheme:
            continue
        target = page.parent / unquote(url.path) if url.path else page
        assert target.exists(), (page, link)
        if url.fragment:
            headings = re.findall(r"^#+ (.+)$", target.read_text(), re.M)
            anchors = {re.sub(r"[^\w -]", "", h.lower()).replace(" ", "-") for h in headings}
            assert unquote(url.fragment) in anchors, (page, link)
        count += 1
print(f"Checked {count} local references across {len(pages)} pages")
