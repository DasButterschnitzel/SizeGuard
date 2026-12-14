#!/usr/bin/env python3
"""Prüft die übersetzten strings.xml gegen das Deutsche (values-de).

- gleiche Schlüssel (string und plurals), keine fehlenden, keine überzähligen
- gleiche Platzhalter (%1$s, %d …) wie im Deutschen
- Mehrzahlformen nach CLDR für die jeweilige Sprache
- Apostrophe maskiert (\\'), sonst schneidet Android den Text ab
- kein normales Leerzeichen zwischen Zahl-Platzhalter und Einheit (MB/KB)

Aufruf: python3 tools/check_strings.py  (Exit-Code 1 bei Fehlern)
"""
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

RES = Path(__file__).resolve().parent.parent / "app/src/main/res"
# CLDR-Kategorien für ganze Zahlen, die Android tatsächlich auswählt
PLURALS = {
    "values": {"one", "other"},
    "values-de": {"one", "other"},
    "values-es": {"one", "many", "other"},
    "values-fr": {"one", "many", "other"},
    "values-it": {"one", "many", "other"},
    "values-pt-rBR": {"one", "many", "other"},
    "values-nl": {"one", "other"},
    "values-tr": {"one", "other"},
    "values-pl": {"one", "few", "many", "other"},
    "values-in": {"other"},
}
PH = re.compile(r"%(?:\d+\$)?[sdf]")


def load(folder):
    root = ET.parse(RES / folder / "strings.xml").getroot()
    strings, plurals = {}, {}
    for el in root:
        if el.get("translatable") == "false":
            continue
        name = el.get("name")
        if el.tag == "string":
            strings[name] = "".join(el.itertext())
        elif el.tag == "plurals":
            plurals[name] = {i.get("quantity"): "".join(i.itertext()) for i in el.findall("item")}
    return strings, plurals


def placeholders(text):
    return sorted(set(PH.findall(text)))


def text_problems(text):
    out = []
    if re.search(r"(?<!\\)'", text):
        out.append("Apostroph nicht maskiert")
    if re.search(r"%(?:\d+\$)?[sd] (MB|KB|Mo|Ko)\b", text):
        out.append("normales Leerzeichen vor Einheit (\\u00A0 nehmen)")
    return out


def main():
    ref_s, ref_p = load("values-de")
    folders = sorted(p.name for p in RES.iterdir() if p.name.startswith("values") and (p / "strings.xml").exists())
    errors = 0
    for folder in folders:
        if folder == "values-de":
            continue
        s, p = load(folder)
        problems = []
        for k in sorted(set(ref_s) - set(s)):
            problems.append(f"fehlt: {k}")
        for k in sorted(set(s) - set(ref_s)):
            problems.append(f"überzählig: {k}")
        for k in sorted(set(ref_p) - set(p)):
            problems.append(f"fehlt (plurals): {k}")
        for k in sorted(set(p) - set(ref_p)):
            problems.append(f"überzählig (plurals): {k}")
        for k, v in s.items():
            if k in ref_s and placeholders(v) != placeholders(ref_s[k]):
                problems.append(f"{k}: Platzhalter {placeholders(v)} statt {placeholders(ref_s[k])}")
            problems += [f"{k}: {m}" for m in text_problems(v)]
        need = PLURALS.get(folder)
        for k, items in p.items():
            if need is not None and set(items) != need:
                problems.append(f"{k}: Mehrzahlformen {sorted(items)} statt {sorted(need)}")
            if k in ref_p:
                ref_other = placeholders(ref_p[k]["other"])
                if placeholders(items.get("other", "")) != ref_other:
                    problems.append(f"{k}/other: Platzhalter {placeholders(items.get('other', ''))} statt {ref_other}")
                for q, v in items.items():
                    if not set(placeholders(v)) <= set(ref_other):
                        problems.append(f"{k}/{q}: unbekannter Platzhalter")
                    problems += [f"{k}/{q}: {m}" for m in text_problems(v)]
        status = "OK" if not problems else f"{len(problems)} Fehler"
        print(f"{folder}: {len(s)} Texte, {len(p)} Mehrzahl-Texte – {status}")
        for m in problems:
            print("   ", m)
        errors += len(problems)
    sys.exit(1 if errors else 0)


if __name__ == "__main__":
    main()
