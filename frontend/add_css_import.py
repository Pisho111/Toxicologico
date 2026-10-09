# Read the current App.tsx
with open('src/App.tsx', 'r') as f:
    content = f.read()

# Add the new CSS import
old_imports = '''import './styles/global.css'
import './styles/comfort-surveys.css' '''

new_imports = '''import './styles/global.css'
import './styles/comfort-surveys.css'
import './styles/sidebar-profile.css' '''

content = content.replace(old_imports, new_imports)

with open('src/App.tsx', 'w') as f:
    f.write(content)

print("CSS import added!")