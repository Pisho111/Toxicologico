# Read the current App.tsx
with open('src/App.tsx', 'r') as f:
    content = f.read()

# Add the collapsed class to sidebar
old_sidebar = '''<aside className="sidebar" style={{ width: sidebarWidth } as React.CSSProperties}>'''

new_sidebar = '''<aside className={`sidebar${collapsed ? ' collapsed' : ''}`} style={{ width: sidebarWidth } as React.CSSProperties}>'''

content = content.replace(old_sidebar, new_sidebar)

with open('src/App.tsx', 'w') as f:
    f.write(content)

print("Added collapsed class to sidebar!")