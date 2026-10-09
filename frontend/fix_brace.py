# Read the current App.tsx
with open('src/App.tsx', 'r') as f:
    content = f.read()

# Fix the extra closing brace
content = content.replace('    </section>\n  )\n}\n}\n\nfunction AuthenticatedApp()', '    </section>\n  )\n}\n\nfunction AuthenticatedApp()')

with open('src/App.tsx', 'w') as f:
    f.write(content)

print("Extra brace removed!")