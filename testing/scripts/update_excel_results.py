"""
Updates testing/RentMate_AI_300_Test_Cases.xlsx with real execution results
from pytest JUnit/JSON reports and load_report.json.
"""

import json
import os
import datetime
import openpyxl

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
XLSX_PATH = os.path.join(ROOT, "RentMate_AI_300_Test_Cases.xlsx")
STATUS_JSON = os.path.join(ROOT, "reports", "execution_status.json")


def main():
    if not os.path.exists(STATUS_JSON):
        raise FileNotFoundError(f"Missing {STATUS_JSON}")

    with open(STATUS_JSON, "r", encoding="utf-8") as f:
        status_map = json.load(f)

    wb = openpyxl.load_workbook(XLSX_PATH)
    today = datetime.date.today().isoformat()

    for sheet_name in ["All 300 Test Cases", "API", "Selenium", "Appium", "Vulnerability", "Load"]:
        if sheet_name not in wb.sheetnames:
            continue
        ws = wb[sheet_name]
        headers = [cell.value for cell in ws[1]]
        col_idx = {h: i + 1 for i, h in enumerate(headers)}

        for extra_col in ["Actual Result", "Defect Reference", "Execution Date"]:
            if extra_col not in col_idx:
                new_col = ws.max_column + 1
                ws.cell(row=1, column=new_col, value=extra_col)
                col_idx[extra_col] = new_col

        tc_col = col_idx["Test Case ID"]
        st_col = col_idx["Execution Status"]
        act_col = col_idx["Actual Result"]
        def_col = col_idx["Defect Reference"]
        dt_col = col_idx["Execution Date"]

        for r in range(2, ws.max_row + 1):
            tc_id = ws.cell(row=r, column=tc_col).value
            if not tc_id:
                continue
            info = status_map.get(tc_id)
            if info:
                ws.cell(row=r, column=st_col, value=info["status"])
                ws.cell(row=r, column=act_col, value=info["actual"])
                ws.cell(row=r, column=def_col, value=info.get("defect", ""))
                ws.cell(row=r, column=dt_col, value=today)

    wb.save(XLSX_PATH)
    print(f"Updated {XLSX_PATH} successfully.")


if __name__ == "__main__":
    main()
