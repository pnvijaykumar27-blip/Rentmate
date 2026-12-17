import datetime
import glob
import json
import xml.etree.ElementTree as ET
from pathlib import Path

import openpyxl
from openpyxl.chart import BarChart, PieChart, Reference
from openpyxl.formatting.rule import CellIsRule
from openpyxl.styles import Alignment, Border, Font, PatternFill, Side
from openpyxl.utils import get_column_letter
from openpyxl.worksheet.datavalidation import DataValidation

ROOT = Path(__file__).resolve().parents[2]
MASTER_XLSX = ROOT / "testing" / "test-cases" / "Complete_Software_Testing_Suite.xlsx"
OUT_XLSX = ROOT / "RentMate_AI_1200_Test_Cases_and_Test_Summary.xlsx"

WEB_JUNIT = ROOT / "testing" / "website" / "reports" / "website_junit.xml"
SEC_JUNIT = ROOT / "testing" / "security" / "reports" / "security_junit.xml"
PERF_JSON = ROOT / "testing" / "performance" / "reports" / "load_report.json"
ANDROID_JUNIT_DIR = ROOT / "app" / "build" / "test-results" / "testDebugUnitTest"

HEADER_FILL = PatternFill("solid", fgColor="079B68")
SUBHEADER_FILL = PatternFill("solid", fgColor="E8FFF2")
TOTAL_FILL = PatternFill("solid", fgColor="D5F7E5")
ZEBRA_FILL = PatternFill("solid", fgColor="F7FBF9")

PASS_FILL = PatternFill("solid", fgColor="DCFCE7")
FAIL_FILL = PatternFill("solid", fgColor="FEE2E2")
BLOCKED_FILL = PatternFill("solid", fgColor="FEF3C7")
NOT_EXEC_FILL = PatternFill("solid", fgColor="F3F4F6")

STATUS_STYLES = {
    "Pass": (PASS_FILL, Font(bold=True, color="166534")),
    "Fail": (FAIL_FILL, Font(bold=True, color="991B1B")),
    "Blocked": (BLOCKED_FILL, Font(bold=True, color="92400E")),
    "Not Executed": (NOT_EXEC_FILL, Font(bold=False, color="4B5563")),
}

THIN_BORDER = Border(
    left=Side(style="thin", color="D1D5DB"),
    right=Side(style="thin", color="D1D5DB"),
    top=Side(style="thin", color="D1D5DB"),
    bottom=Side(style="thin", color="D1D5DB"),
)


def parse_android_junit() -> list[dict]:
    cases = []
    for xml_path in sorted(glob.glob(str(ANDROID_JUNIT_DIR / "*.xml"))):
        root = ET.parse(xml_path).getroot()
        filename = Path(xml_path).name
        for tc in root.findall("testcase"):
            name = tc.attrib.get("name", "unknown_test")
            classname = tc.attrib.get("classname", "")
            time_s = tc.attrib.get("time", "0")
            fail = tc.find("failure")
            err = tc.find("error")
            if fail is not None or err is not None:
                node = fail if fail is not None else err
                msg = (node.attrib.get("message") or node.text or "Failure").strip().splitlines()[0]
                status = "Fail"
                actual = f"JUnit test {name} FAILED ({msg}) in {time_s}s."
            else:
                status = "Pass"
                actual = f"JUnit test {name} PASSED in {time_s}s."
            cases.append(
                {
                    "name": name,
                    "classname": classname,
                    "status": status,
                    "actual": actual,
                    "remarks": f"Verified via {filename}",
                }
            )
    return cases


def parse_pytest_junit(xml_path: Path) -> list[dict]:
    if not xml_path.exists():
        return []
    root = ET.parse(xml_path).getroot()
    cases = []
    for tc in root.findall(".//testcase"):
        name = tc.attrib.get("name", "")
        time_s = tc.attrib.get("time", "0")
        fail = tc.find("failure")
        err = tc.find("error")
        skip = tc.find("skipped")
        if fail is not None or err is not None:
            status = "Fail"
            actual = f"Pytest case {name} FAILED in {time_s}s."
        elif skip is not None:
            status = "Blocked"
            actual = f"Pytest case {name} SKIPPED."
        else:
            status = "Pass"
            actual = f"Pytest case {name} PASSED in {time_s}s."
        cases.append(
            {
                "name": name,
                "status": status,
                "actual": actual,
                "remarks": f"Verified via {xml_path.name}",
            }
        )
    return cases


def add_status_conditional_formatting(ws, cell_range: str) -> None:
    for val, (fill, font) in STATUS_STYLES.items():
        rule = CellIsRule(operator="equal", formula=[f'"{val}"'], stopIfTrue=True, fill=fill, font=font)
        ws.conditional_formatting.add(cell_range, rule)


def main() -> None:
    src_wb = openpyxl.load_workbook(MASTER_XLSX)
    out_wb = openpyxl.Workbook()
    default_ws = out_wb.active

    today = datetime.date.today().isoformat()

    # (source_sheet, target_sheet, summary_label)
    sheet_map = [
        ("Mobile Application Testing", "Mobile App Testing", "Mobile Application Testing"),
        ("Website Testing", "Website Testing", "Website Testing"),
        ("Security Testing", "Security Testing", "Security Testing"),
        ("Load and Performance Testing", "Load Performance Testing", "Load and Performance Testing"),
    ]

    android_junit = parse_android_junit()
    web_junit = parse_pytest_junit(WEB_JUNIT)
    sec_junit = parse_pytest_junit(SEC_JUNIT)
    with open(PERF_JSON, "r", encoding="utf-8") as f:
        perf_results = json.load(f).get("results", [])

    # 1. Build Test Summary sheet
    summary = out_wb.create_sheet("Test Summary", 0)
    out_wb.remove(default_ws)
    summary.views.sheetView[0].showGridLines = True

    summary.merge_cells("A1:I1")
    summary["A1"] = "RentMate AI — 1,200 Test Cases & Execution Summary Dashboard"
    summary["A1"].font = Font(bold=True, size=15, color="FFFFFF")
    summary["A1"].fill = HEADER_FILL
    summary["A1"].alignment = Alignment(horizontal="left", vertical="center", indent=1)
    summary.row_dimensions[1].height = 34

    summary.merge_cells("A2:I2")
    summary["A2"] = f"Last Updated: {today} | Dynamic formulas recalculate automatically when test statuses are updated."
    summary["A2"].font = Font(italic=True, size=10, color="102D29")
    summary["A2"].fill = SUBHEADER_FILL
    summary["A2"].alignment = Alignment(horizontal="left", vertical="center", indent=1)
    summary.row_dimensions[2].height = 22

    sum_headers = [
        "Category / Worksheet",
        "Total Cases",
        "Executed",
        "Passed",
        "Failed",
        "Blocked",
        "Not Executed",
        "Pass % (of Total)",
        "Progress %",
    ]
    summary.row_dimensions[4].height = 26
    for col_i, h in enumerate(sum_headers, start=1):
        c = summary.cell(4, col_i, h)
        c.font = Font(bold=True, size=10, color="FFFFFF")
        c.fill = HEADER_FILL
        c.alignment = Alignment(horizontal="center", vertical="center", wrap_text=True)
        c.border = THIN_BORDER

    for idx, (_, target_sheet, label) in enumerate(sheet_map, start=5):
        summary.row_dimensions[idx].height = 22
        summary.cell(idx, 1, label).font = Font(bold=True, color="102D29")
        # Total Cases = Executed + Not Executed
        summary.cell(idx, 2, f"=C{idx}+G{idx}")
        # Executed = Passed + Failed + Blocked
        summary.cell(idx, 3, f"=D{idx}+E{idx}+F{idx}")
        summary.cell(idx, 4, f'=COUNTIF(\'{target_sheet}\'!H2:H301,"Pass")')
        summary.cell(idx, 5, f'=COUNTIF(\'{target_sheet}\'!H2:H301,"Fail")')
        summary.cell(idx, 6, f'=COUNTIF(\'{target_sheet}\'!H2:H301,"Blocked")')
        summary.cell(idx, 7, f'=COUNTIF(\'{target_sheet}\'!H2:H301,"Not Executed")')
        summary.cell(idx, 8, f"=IF(B{idx}=0,0,D{idx}/B{idx}*100)")
        summary.cell(idx, 9, f"=IF(B{idx}=0,0,C{idx}/B{idx}*100)")

        for col_i in range(1, 10):
            cell = summary.cell(idx, col_i)
            cell.border = THIN_BORDER
            if idx % 2 == 0:
                cell.fill = ZEBRA_FILL
            cell.alignment = Alignment(horizontal="left" if col_i == 1 else "center", vertical="center")
            if col_i in (8, 9):
                cell.number_format = '0.00"%"'
            elif col_i >= 2:
                cell.number_format = "#,##0"

    total_row = 9
    summary.row_dimensions[total_row].height = 25
    summary.cell(total_row, 1, "TOTAL (ALL SUITES)")
    summary.cell(total_row, 2, "=C9+G9")
    summary.cell(total_row, 3, "=D9+E9+F9")
    for col_i in range(4, 8):
        col_letter = get_column_letter(col_i)
        summary.cell(total_row, col_i, f"=SUM({col_letter}5:{col_letter}8)")
    summary.cell(total_row, 8, f"=IF(B{total_row}=0,0,D{total_row}/B{total_row}*100)")
    summary.cell(total_row, 9, f"=IF(B{total_row}=0,0,C{total_row}/B{total_row}*100)")

    for col_i in range(1, 10):
        cell = summary.cell(total_row, col_i)
        cell.font = Font(bold=True, size=11, color="102D29")
        cell.fill = TOTAL_FILL
        cell.border = THIN_BORDER
        cell.alignment = Alignment(horizontal="left" if col_i == 1 else "center", vertical="center")
        if col_i in (8, 9):
            cell.number_format = '0.00"%"'
        elif col_i >= 2:
            cell.number_format = "#,##0"

    # Helper table for Overall Distribution Pie Chart (rows 12-16, cols A-B)
    summary["A11"] = "Overall Status Distribution"
    summary["A11"].font = Font(bold=True, size=11, color="079B68")
    dist_rows = [
        ("Passed", "=D9"),
        ("Failed", "=E9"),
        ("Blocked", "=F9"),
        ("Not Executed", "=G9"),
    ]
    for offset, (lbl, formula) in enumerate(dist_rows, start=12):
        summary.cell(offset, 1, lbl).border = THIN_BORDER
        c = summary.cell(offset, 2, formula)
        c.border = THIN_BORDER
        c.number_format = "#,##0"

    # Chart 1: Overall Pass/Fail/Blocked/Not Executed Distribution (Pie)
    pie = PieChart()
    pie.title = "Overall Test Status Distribution (1,200 Cases)"
    pie.style = 10
    pie_data = Reference(summary, min_col=2, min_row=12, max_row=15)
    pie_cats = Reference(summary, min_col=1, min_row=12, max_row=15)
    pie.add_data(pie_data, titles_from_data=False)
    pie.set_categories(pie_cats)
    pie.width = 14
    pie.height = 8.5
    summary.add_chart(pie, "A18")

    # Chart 2: Category-wise Execution Breakdown (Bar)
    cat_bar = BarChart()
    cat_bar.type = "col"
    cat_bar.grouping = "stacked"
    cat_bar.title = "Category-Wise Test Execution Breakdown"
    cat_bar.y_axis.title = "Test Cases"
    cat_bar.x_axis.title = "Suite"
    cat_data = Reference(summary, min_col=4, max_col=7, min_row=4, max_row=8)
    cat_cats = Reference(summary, min_col=1, min_row=5, max_row=8)
    cat_bar.add_data(cat_data, titles_from_data=True)
    cat_bar.set_categories(cat_cats)
    cat_bar.width = 16
    cat_bar.height = 8.5
    summary.add_chart(cat_bar, "E18")

    # Chart 3: Overall Execution Progress % & Pass % by Category (Bar)
    prog_bar = BarChart()
    prog_bar.type = "col"
    prog_bar.title = "Category Pass % vs Progress %"
    prog_bar.y_axis.title = "Percentage (%)"
    prog_data = Reference(summary, min_col=8, max_col=9, min_row=4, max_row=9)
    prog_cats = Reference(summary, min_col=1, min_row=5, max_row=9)
    prog_bar.add_data(prog_data, titles_from_data=True)
    prog_bar.set_categories(prog_cats)
    prog_bar.width = 16
    prog_bar.height = 8.5
    summary.add_chart(prog_bar, "A36")

    # Instructions block
    summary["E36"] = "Instructions for Updating Test Status"
    summary["E36"].font = Font(bold=True, size=11, color="079B68")
    instructions = [
        "1. Open the target category worksheet (Mobile App, Website, Security, or Load Performance).",
        "2. Locate the Test Case ID and update Column H (Status) using the dropdown: Pass, Fail, Blocked, or Not Executed.",
        "3. Record the observed output in Column G (Actual Result), Defect ID in Column K (if Fail), Date in Column L, and Tester in Column M.",
        "4. Return to 'Test Summary' — all counts, Pass %, Progress %, Totals, and Charts update automatically.",
        "5. Never mark unexecuted tests as Pass; leave pending cases as Not Executed.",
    ]
    for i, text in enumerate(instructions, start=37):
        summary.merge_cells(start_row=i, start_column=5, end_row=i, end_column=9)
        summary.cell(i, 5, text).font = Font(size=10, color="374151")

    sum_widths = [30, 14, 14, 12, 12, 12, 15, 18, 15]
    for col_i, w in enumerate(sum_widths, start=1):
        summary.column_dimensions[get_column_letter(col_i)].width = w

    # 2. Build the 4 Test Case Worksheets (300 rows each = 1,200 cases)
    target_headers = [
        "Test Case ID",
        "Module",
        "Test Scenario",
        "Test Steps",
        "Test Data",
        "Expected Result",
        "Actual Result",
        "Status",
        "Priority",
        "Severity",
        "Defect ID",
        "Execution Date",
        "Tester",
        "Remarks",
    ]

    for src_name, dst_name, _ in sheet_map:
        src_ws = src_wb[src_name]
        dst_ws = out_wb.create_sheet(dst_name)
        dst_ws.freeze_panes = "A2"
        dst_ws.auto_filter.ref = "A1:N301"

        dst_ws.row_dimensions[1].height = 26
        for c_i, h in enumerate(target_headers, start=1):
            c = dst_ws.cell(1, c_i, h)
            c.font = Font(bold=True, size=10, color="FFFFFF")
            c.fill = HEADER_FILL
            c.alignment = Alignment(horizontal="center", vertical="center", wrap_text=True)
            c.border = THIN_BORDER

        for r in range(2, src_ws.max_row + 1):
            # Source columns: 0:ID, 1:Platform, 2:Module, 3:Type, 4:Scenario, 5:Pre, 6:Steps, 7:Data, 8:Expected, 9:Actual, 10:Status, 11:Priority, 12:Severity, 13:Auto, 14:Evidence, 15:Remarks
            s_vals = [src_ws.cell(r, c).value for c in range(1, src_ws.max_column + 1)]
            tc_id = s_vals[0]
            module = s_vals[2]
            scenario = s_vals[4]
            steps = s_vals[6]
            test_data = s_vals[7]
            expected = s_vals[8]
            actual = ""
            status = "Not Executed"
            priority = s_vals[11]
            severity = s_vals[12]
            defect_id = ""
            exec_date = ""
            tester = ""
            remarks = s_vals[15] or ""

            idx_num = r - 2
            if dst_name == "Mobile App Testing":
                if idx_num < 3:
                    status = "Blocked"
                    actual = "Appium test skipped locally: Appium Server (127.0.0.1:4723) / Android Emulator not running."
                    exec_date = today
                    tester = "Automated (Appium)"
                    remarks = "Blocked by missing local Appium/Emulator; see testing/mobile/reports/mobile_junit.xml"
                elif 3 <= idx_num < 3 + len(android_junit):
                    ju = android_junit[idx_num - 3]
                    module = "Android Unit Tests"
                    scenario = f"Execute JUnit test `{ju['name']}` in `{ju['classname']}`."
                    steps = "Run `./gradlew :app:testDebugUnitTest --no-daemon`"
                    test_data = ju["classname"]
                    expected = f"JUnit test `{ju['name']}` passes without exceptions."
                    actual = ju["actual"]
                    status = ju["status"]
                    exec_date = today
                    tester = "Automated (Gradle JUnit / CI)"
                    remarks = ju["remarks"]
            elif dst_name == "Website Testing":
                if idx_num < len(web_junit):
                    wj = web_junit[idx_num]
                    actual = wj["actual"]
                    status = wj["status"]
                    exec_date = today
                    tester = "Automated (Selenium / CI)"
                    remarks = wj["remarks"]
            elif dst_name == "Security Testing":
                if idx_num < len(sec_junit):
                    sj = sec_junit[idx_num]
                    actual = sj["actual"]
                    status = sj["status"]
                    exec_date = today
                    tester = "Automated (Pytest Security / CI)"
                    remarks = sj["remarks"]
            elif dst_name == "Load Performance Testing":
                if idx_num < len(perf_results):
                    pr = perf_results[idx_num]
                    status = "Pass" if pr.get("errors", 0) == 0 else "Fail"
                    actual = (
                        f"Concurrency {pr['concurrency']}: {pr['total_requests']} requests, "
                        f"{pr['errors']} errors ({pr['error_rate_pct']}%), RPS={pr['rps']}, p95={pr['p95_ms']}ms."
                    )
                    exec_date = today
                    tester = "Automated (Python Load Suite)"
                    remarks = "Verified via testing/performance/reports/load_report.json"

            out_row = [
                tc_id,
                module,
                scenario,
                steps,
                test_data,
                expected,
                actual,
                status,
                priority,
                severity,
                defect_id,
                exec_date,
                tester,
                remarks,
            ]

            for c_i, val in enumerate(out_row, start=1):
                cell = dst_ws.cell(r, c_i, val)
                cell.border = THIN_BORDER
                cell.alignment = Alignment(vertical="top", wrap_text=True)
                if c_i == 8:
                    fill, font = STATUS_STYLES.get(status, STATUS_STYLES["Not Executed"])
                    cell.fill = fill
                    cell.font = font
                    cell.alignment = Alignment(horizontal="center", vertical="center")
                elif r % 2 == 0:
                    cell.fill = ZEBRA_FILL

        dv = DataValidation(type="list", formula1='"Pass,Fail,Blocked,Not Executed"', allow_blank=False)
        dst_ws.add_data_validation(dv)
        dv.add("H2:H301")
        add_status_conditional_formatting(dst_ws, "H2:H301")

        widths = [14, 24, 40, 42, 26, 36, 40, 15, 11, 11, 12, 14, 24, 30]
        for c_i, w in enumerate(widths, start=1):
            dst_ws.column_dimensions[get_column_letter(c_i)].width = w

    out_wb.save(OUT_XLSX)
    print(f"Successfully generated {OUT_XLSX}")


if __name__ == "__main__":
    main()
