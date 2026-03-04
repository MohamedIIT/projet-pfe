import pandas as pd
import numpy as np

ROWS = 10000

# Base File (Source)
data_source = {
    'ID': [f'CUST_{i:04d}' for i in range(ROWS)],
    'Status': np.random.choice(['ACTIVE', 'INACTIVE', 'SUSPENDED'], ROWS),
    'Balance': np.random.uniform(0.0, 5000.0, ROWS).round(2)
}
df_source = pd.DataFrame(data_source)
df_source.to_excel('source.xlsx', sheet_name='Customers', index=False)

# Target File with seeded errors
data_target = data_source.copy()

# 1. Modify some balances (MISMATCH)
for i in range(0, 100, 5):
    data_target['Balance'][i] += 100.50

# 2. Modify some Status values (MISMATCH)
for i in range(1, 100, 7):
    data_target['Status'][i] = 'UNKNOWN'

df_target = pd.DataFrame(data_target)

# 3. Add Orphans Right (MISSING IN TARGET)
df_target = df_target.drop([50, 51, 52])

# 4. Add Orphans Left (MISSING IN SOURCE)
new_rows = pd.DataFrame({
    'ID': ['CUST_99991', 'CUST_99992'],
    'Status': ['ACTIVE', 'ACTIVE'],
    'Balance': [100.0, 200.0]
})
df_target = pd.concat([df_target, new_rows], ignore_index=True)

df_target.to_excel('target.xlsx', sheet_name='Customers', index=False)

print(f"Generated source.xlsx ({ROWS} rows) and target.xlsx with seeded errors.")
