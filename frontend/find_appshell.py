with open('src/App.tsx', 'r') as f:
    content = f.read()

# Find the AppShell function start and end
start = content.find('function AppShell() {')
if start == -1:
    print("AppShell not found!")
    exit(1)

# Find the matching closing brace for the function
brace_count = 0
end = start
in_string = False
string_char = None
for i, char in enumerate(content[start:], start):
    if char in ('"', "'", '`') and (i == 0 or content[i-1] != '\\'):
        if not in_string:
            in_string = True
            string_char = char
        elif char == string_char:
            in_string = False
            string_char = None
    elif not in_string:
        if char == '{':
            brace_count += 1
        elif char == '}':
            brace_count -= 1
            if brace_count == 0:
                end = i + 1
                break

print(f"Found AppShell from {start} to {end}")
print("Length:", len(content[start:end]))