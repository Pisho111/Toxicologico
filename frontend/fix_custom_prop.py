# Read the current App.tsx
with open('src/App.tsx', 'r') as f:
    content = f.read()

# Fix the style with custom property - use a different approach
old_div = '''<div className="app-shell" style={{ '--sidebar-width': `${sidebarWidth}px` }}>'''

new_div = '''<div className="app-shell" data-sidebar-width={sidebarWidth}>'''

content = content.replace(old_div, new_div)

# Also update the main-area to use data attribute or class
# The CSS will use the data attribute

with open('src/App.tsx', 'w') as f:
    f.write(content)

print("Fixed custom property issue!")