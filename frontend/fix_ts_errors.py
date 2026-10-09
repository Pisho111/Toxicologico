# Read the current App.tsx
with open('src/App.tsx', 'r') as f:
    content = f.read()

# Fix unused imports - remove BriefcaseBusiness, Building2, ChevronDown
old_imports = '''import {
  ArrowRight,
  BriefcaseBusiness,
  Building2,
  Check,
  ChevronDown,
  ChevronLeft,
  CircleCheck,
  ClipboardList,
  Download,
  FileText,
  LayoutGrid,
  LogOut,
  Pencil,
  Plus,
  Search,
  ShieldCheck,
  Stethoscope,
  UsersRound,
  UserRound,
  UserRoundX,
  X,
} from 'lucide-react\''''

new_imports = '''import {
  ArrowRight,
  Check,
  ChevronLeft,
  CircleCheck,
  ClipboardList,
  Download,
  FileText,
  LayoutGrid,
  LogOut,
  Pencil,
  Plus,
  Search,
  ShieldCheck,
  Stethoscope,
  UsersRound,
  UserRound,
  UserRoundX,
  X,
} from 'lucide-react\''''

content = content.replace(old_imports, new_imports)

# Fix implicit any type for parameter 'c'
old_toggle = '''return { collapsed, setCollapsed, toggle: () => setCollapsed((c) => !c) }'''

new_toggle = '''return { collapsed, setCollapsed, toggle: () => setCollapsed((c: boolean) => !c) }'''

content = content.replace(old_toggle, new_toggle)

# Fix CSS custom property - use style object properly
old_style = '''style={{ '--sidebar-width': \`${sidebarWidth}px\` }}'''

new_style = '''style={{ '--sidebar-width': `${sidebarWidth}px` } as React.CSSProperties}'''

content = content.replace(old_style, new_style)

old_style2 = '''style={{ width: sidebarWidth }}'''

new_style2 = '''style={{ width: sidebarWidth } as React.CSSProperties}'''

content = content.replace(old_style2, new_style2)

old_style3 = '''style={{ marginLeft: sidebarWidth }}'''

new_style3 = '''style={{ marginLeft: sidebarWidth } as React.CSSProperties}'''

content = content.replace(old_style3, new_style3)

with open('src/App.tsx', 'w') as f:
    f.write(content)

print("TypeScript errors fixed!")