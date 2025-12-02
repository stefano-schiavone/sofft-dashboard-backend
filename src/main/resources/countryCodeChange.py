import json
import re

import pycountry

input_file = "../resources/adresses.json"
output_file = "companies_alpha3.json"

# Read entire file
with open(input_file, "r", encoding="utf-8") as f:
    content = f.read()

# Remove ellipsis if present
content = content.replace("...", "")

# Ensure the content is wrapped in []
content = content.strip()
if not content.startswith("["):
    content = "[" + content
if not content.endswith("]"):
    content = content + "]"

# Remove trailing commas before closing brackets/braces
content = re.sub(r",(\s*[\]\}])", r"\1", content)

# Load JSON safely
try:
    data = json.loads(content)
except json.JSONDecodeError as e:
    print("JSON still invalid:", e)
    exit(1)

# Convert country codes
for company in data:
    alpha2 = company.get("countryCode")
    if alpha2:
        country = pycountry.countries.get(alpha_2=alpha2)
        if country:
            company["countryCode"] = country.alpha_3

# Save updated JSON
with open(output_file, "w", encoding="utf-8") as f:
    json.dump(data, f, indent=2, ensure_ascii=False)

print(f"Converted country codes saved to {output_file}")

