#!/usr/bin/env python3
"""shiroikuma-termux-x11: every translatable string of values/ must exist in values-ja/, with the
same placeholders. Run from the repository root; exits 1 on a gap. buildFork runs it first.

Exempt: strings marked translatable="false"; lorie_app_name (the brand, written through an XML
entity); the string arrays that are machine values, and those upstream uses for labels and stored
values at once (their labels are shiroikuma_value_labels)."""
import glob, re, sys
import xml.etree.ElementTree as ET

RES = 'lorie/src/main/res'
EXEMPT_STRINGS = {'lorie_app_name'}
LABEL_ARRAYS = {'touchscreenInputModesEntries', 'screenIdleTimeoutEntries', 'transformCapturedPointerEntries', 'shiroikuma_value_labels'}
PLACEHOLDER = re.compile(r'%(?:\d+\$)?[sd]')


def load(directory):
    strings, arrays = {}, {}
    for path in sorted(glob.glob('%s/%s/*.xml' % (RES, directory))):
        text = open(path, encoding='utf-8').read()
        text = re.sub(r'<!DOCTYPE[^\]]*\]>', '', text)          # upstream's entity block
        text = re.sub(r'&[A-Z_0-9]+;', 'ENTITY', text)
        root = ET.fromstring(text)
        for e in root.findall('string'):
            if e.get('translatable') != 'false':
                strings[e.get('name')] = ''.join(e.itertext())
        for e in root.findall('string-array'):
            if e.get('translatable') != 'false':
                arrays[e.get('name')] = [''.join(i.itertext()) for i in e.findall('item')]
    return strings, arrays


en, en_arrays = load('values')
ja, ja_arrays = load('values-ja')
problems = []
for key in sorted(set(en) - EXEMPT_STRINGS):
    if key not in ja:
        problems.append('missing in values-ja: %s' % key)
    elif sorted(PLACEHOLDER.findall(en[key])) != sorted(PLACEHOLDER.findall(ja[key])):
        problems.append('placeholders differ: %s' % key)
for key in sorted(set(ja) - set(en)):
    problems.append('only in values-ja: %s' % key)
for key in sorted(LABEL_ARRAYS):
    if key not in ja_arrays:
        problems.append('array missing in values-ja: %s' % key)
    elif len(ja_arrays[key]) != len(en_arrays.get(key, [])):
        problems.append('array length differs: %s' % key)
for key in sorted(set(ja_arrays) - LABEL_ARRAYS):
    problems.append('array must not be translated (machine values): %s' % key)
print('%d strings and %d label arrays compared, %d problems' % (len(set(en) - EXEMPT_STRINGS), len(LABEL_ARRAYS), len(problems)))
for p in problems:
    print('  ' + p)
sys.exit(1 if problems else 0)
