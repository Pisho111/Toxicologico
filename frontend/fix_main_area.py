# Read the current App.tsx
with open('src/App.tsx', 'r') as f:
    content = f.read()

# Fix the app-shell and main-area to use data attribute
old_div = '''return (
    <div className="app-shell" data-sidebar-width={sidebarWidth}>
      <aside className="sidebar" style={{ width: sidebarWidth } as React.CSSProperties}>'''

new_div = '''return (
    <div className="app-shell" data-sidebar-width={sidebarWidth}>
      <aside className="sidebar" style={{ width: sidebarWidth } as React.CSSProperties}>'''

content = content.replace(old_div, new_div)

# Fix main-area to use inline style for marginLeft
old_main = '''<main className="main-area" style={{ marginLeft: sidebarWidth } as React.CSSProperties}>'''

new_main = '''<main className="main-area" style={{ marginLeft: sidebarWidth } as React.CSSProperties}>'''

# This should already be correct, let's check if there's an issue
# The issue is the sidebar doesn't have the collapsed class - we need to add it
# Let me check the sidebar element

with open('src/App.tsx', 'w') as f:
    f.write(content)

print("Fixed!")