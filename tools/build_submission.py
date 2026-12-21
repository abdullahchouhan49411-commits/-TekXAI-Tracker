#!/usr/bin/env python3
"""Build the CS02310 project document and 20-slide presentation from repository assets."""
from pathlib import Path
from datetime import datetime
import re, math, os
from PIL import Image, ImageDraw, ImageFont
try:
    import pytesseract
except Exception:
    pytesseract = None
from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER, TA_LEFT
from reportlab.lib.pagesizes import A4, landscape
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.lib.units import mm
from reportlab.platypus import (BaseDocTemplate, PageTemplate, Frame, Paragraph, Spacer,
    PageBreak, Image as RLImage, Table, TableStyle, KeepTogether, Flowable)
from reportlab.platypus.tableofcontents import TableOfContents
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.pdfbase import pdfmetrics
from pptx import Presentation
from pptx.util import Inches, Pt
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.enum.shapes import MSO_SHAPE
from pptx.enum.dml import MSO_THEME_COLOR

ROOT = Path(__file__).resolve().parents[1]
SCREEN_DIR = ROOT / "Screenshots"
OUT = ROOT
APP = "TekXAI Tracker"
REPO = "https://github.com/abdullahchouhan49411-commits/-TekXAI-Tracker"
SECTION = "7W"
INSTRUCTOR = os.environ.get("INSTRUCTOR_NAME", "[Instructor name to be confirmed]")
TEAM = [
    ("Abdullah Khan Chouhan", "70147347"),
    ("Muhammad Saad Hashmi", "70146346"),
    ("Hamza Abid", "70147536"),
]
NAVY = (22, 43, 77)
BLUE = (37, 99, 180)
CYAN = (36, 156, 177)
PALE = (239, 245, 252)
DARK = (40, 48, 60)
GREY = (104, 115, 130)
WHITE = (255,255,255)

def font(size=22, bold=False):
    candidates = [
        "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf" if bold else "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",
        "/usr/share/fonts/truetype/liberation2/LiberationSans-Bold.ttf" if bold else "/usr/share/fonts/truetype/liberation2/LiberationSans-Regular.ttf",
    ]
    for f in candidates:
        if Path(f).exists():
            return ImageFont.truetype(f, size)
    return ImageFont.load_default()

def get_screenshots():
    files = [p for p in SCREEN_DIR.iterdir() if p.suffix.lower() in (".png",".jpg",".jpeg",".webp")]
    def stamp(p):
        n=p.name
        m=re.search(r"Screenshot (\d{4}-\d{2}-\d{2}) (\d{6})", n)
        if m:
            return datetime.strptime(m.group(1)+m.group(2), "%Y-%m-%d%H%M%S")
        m=re.search(r"WhatsApp Image (\d{4}-\d{2}-\d{2}) at (\d{2})\.(\d{2})\.(\d{2}) (AM|PM)", n)
        if m:
            h=int(m.group(2))%12
            if m.group(5)=="PM": h+=12
            return datetime.strptime(m.group(1)+f"{h:02d}{m.group(3)}{m.group(4)}", "%Y-%m-%d%H%M%S")
        return datetime.max
    return sorted(files, key=stamp)

def screen_caption(path):
    """Use screen-specific OCR evidence; never infer a screen from generic navigation words."""
    extracted = ""
    if pytesseract is not None:
        try:
            extracted = re.sub(r"\\s+", " ", pytesseract.image_to_string(Image.open(path))).lower()
        except Exception:
            pass
    rules = [
        (("edit leave request", "save leave changes", "update leave request"), "Leave request editing screen"),
        (("leave requests", "apply for leave", "leave approvals", "request leave"), "Leave management screen"),
        (("timesheet", "working days", "total duration", "weekly hours"), "Timesheet screen"),
        (("daily report", "submit today's agenda", "reports history", "work summary"), "Daily reports screen"),
        (("employment contract", "company policy", "hr documents", "document library"), "HR documents screen"),
        (("cloud employee profiles", "search employee", "cloud profile management"), "Cloud employee profiles screen"),
        (("employee performance", "consolidated pdf", "total team", "admin reports"), "Administrator reports screen"),
        (("check in", "check-in", "check out", "check-out", "attendance history"), "Attendance screen"),
        (("dark mode", "reminders", "edit profile", "personal preferences"), "Profile and preferences screen"),
        (("create account", "register your account", "sign up with", "confirm password"), "Employee registration screen"),
        (("welcome back", "forgot password", "sign in to continue", "email address password"), "Login screen"),
        (("good morning", "today's attendance", "attendance overview"), "Employee dashboard screen"),
        (("tekxai tracker", "employee tracking"), "Application entry screen"),
    ]
    scores = [(sum(1 for key in keys if key in extracted), label) for keys, label in rules]
    scores = sorted((item for item in scores if item[0]), reverse=True)
    if scores and (len(scores) == 1 or scores[0][0] > scores[1][0]):
        return scores[0][1]
    return "Application screen capture"

def make_diagram(path, architecture=False):
    w,h=1500,820
    im=Image.new("RGB",(w,h),WHITE); d=ImageDraw.Draw(im)
    title="TekXAI Tracker — Application Architecture" if architecture else "TekXAI Tracker — Use Case Diagram"
    d.text((w//2,32),title,font=font(34,True),fill=NAVY,anchor="mt")
    def box(x,y,bw,bh,text,fill=(239,245,252),outline=BLUE,fs=22):
        d.rounded_rectangle((x,y,x+bw,y+bh),radius=18,fill=fill,outline=outline,width=4)
        lines=text.split("\n")
        yy=y+bh/2-(len(lines)*fs*1.2)/2
        for line in lines:
            d.text((x+bw/2,yy),line,font=font(fs,True),fill=NAVY,anchor="mm"); yy+=fs*1.2
    def arrow(x1,y1,x2,y2,color=GREY):
        d.line((x1,y1,x2,y2),fill=color,width=4)
        ang=math.atan2(y2-y1,x2-x1); L=18
        p1=(x2-L*math.cos(ang-0.5),y2-L*math.sin(ang-0.5))
        p2=(x2-L*math.cos(ang+0.5),y2-L*math.sin(ang+0.5))
        d.polygon([(x2,y2),p1,p2],fill=color)
    if not architecture:
        # actors
        for x,label in [(125,"Employee"),(1375,"Administrator")]:
            d.ellipse((x-35,150,x+35,220),outline=CYAN,width=5)
            d.line((x,220,x,310),fill=CYAN,width=5); d.line((x-55,255,x+55,255),fill=CYAN,width=5)
            d.line((x,310,x-45,375),fill=CYAN,width=5); d.line((x,310,x+45,375),fill=CYAN,width=5)
            d.text((x,405),label,font=font(22,True),fill=NAVY,anchor="mm")
        uses=[("Register / Login",370,150),("Attendance & Breaks",670,150),("Timesheet / Reports",970,150),
              ("Leave CRUD",370,350),("HR Documents",670,350),("Profile / Preferences",970,350),
              ("Review Reports",520,570),("Approve / Reject Leave",850,570)]
        for label,x,y in uses:
            d.ellipse((x,y,x+230,y+92),fill=PALE,outline=BLUE,width=4)
            d.multiline_text((x+115,y+46),label,font=font(19,True),fill=NAVY,anchor="mm",align="center")
        for x in [485,785,1085]:
            arrow(195,270,x,195)
        for x in [485,785,1085]:
            arrow(195,270,x,395)
        arrow(1305,270,635,615); arrow(1305,270,965,615)
        d.text((750,760),"External services: Firebase Authentication • Cloud Firestore • Realtime Database",font=font(20),fill=GREY,anchor="mm")
    else:
        box(80,125,300,110,"Activities\nSplash • Login • Signup",fs=21)
        box(440,125,330,110,"MainActivity\nBottom Navigation",fs=22)
        box(830,125,560,110,"Fragments\nDashboard • Timesheet • Reports • Documents • Profile",fs=20)
        box(80,330,300,105,"LeaveActivity\nLeaveEditActivity",fs=21)
        box(440,330,330,105,"CloudProfilesActivity\nAdapters / ViewHolders",fs=21)
        box(830,330,560,105,"Models & Repositories\nUser • Attendance • Leave • Report • HR Document",fs=20)
        box(80,560,300,105,"SharedPreferences\nSession / Theme / Reminders",fill=(232,248,245),outline=CYAN,fs=20)
        box(440,560,330,105,"SQLite\nAttendance • Reports • Leaves • Documents",fill=(232,248,245),outline=CYAN,fs=20)
        box(830,560,560,105,"Firebase Services\nAuthentication • Firestore • Realtime Database",fill=(232,248,245),outline=CYAN,fs=20)
        arrow(380,180,440,180); arrow(770,180,830,180)
        arrow(1100,235,230,330); arrow(1100,235,600,330); arrow(1100,235,1100,330)
        arrow(230,435,230,560); arrow(600,435,600,560); arrow(1100,435,1100,560)
        d.text((750,745),"XML + Material Components • RecyclerView • Glide • Android lifecycle callbacks",font=font(20),fill=GREY,anchor="mm")
    im.save(path)

def make_logo(path):
    # Recreate the repository's launcher mark: blue square with white clock ring/hands.
    im=Image.new("RGB",(500,500),(11,92,213)); d=ImageDraw.Draw(im)
    d.ellipse((95,95,405,405),outline=WHITE,width=28)
    d.line((250,170,250,255),fill=WHITE,width=24)
    d.line((250,255,330,300),fill=WHITE,width=24)
    im.save(path)

def fit_pil(src, maxw, maxh):
    im=Image.open(src).convert("RGB")
    im.thumbnail((maxw,maxh))
    return im

def make_pdf(screens, usecase_img, arch_img, logo):
    pdf=OUT/"CS02310_MAD_7W_TekXAITracker_Document.pdf"
    styles=getSampleStyleSheet()
    styles.add(ParagraphStyle(name="Cover",parent=styles["Title"],fontName="Helvetica-Bold",fontSize=25,leading=31,textColor=colors.HexColor("#162B4D"),alignment=TA_CENTER,spaceAfter=12))
    styles.add(ParagraphStyle(name="Sub",parent=styles["Normal"],fontSize=11,leading=16,textColor=colors.HexColor("#526176"),alignment=TA_CENTER))
    styles.add(ParagraphStyle(name="H1x",parent=styles["Heading1"],fontSize=16,leading=20,textColor=colors.HexColor("#162B4D"),spaceBefore=10,spaceAfter=8,keepWithNext=True))
    styles.add(ParagraphStyle(name="H2x",parent=styles["Heading2"],fontSize=12,leading=16,textColor=colors.HexColor("#2563B4"),spaceBefore=8,spaceAfter=5,keepWithNext=True))
    styles.add(ParagraphStyle(name="Bodyx",parent=styles["BodyText"],fontSize=9.2,leading=13,spaceAfter=6))
    styles.add(ParagraphStyle(name="Smallx",parent=styles["BodyText"],fontSize=8,leading=10,textColor=colors.HexColor("#667085")))
    styles.add(ParagraphStyle(name="Captionx",parent=styles["BodyText"],fontSize=8.5,leading=11,textColor=colors.HexColor("#344054"),alignment=TA_CENTER,spaceAfter=8))
    class Doc(BaseDocTemplate):
        def afterFlowable(self, flowable):
            if isinstance(flowable, Paragraph) and flowable.style.name in ("H1x","H2x"):
                level=0 if flowable.style.name=="H1x" else 1
                txt=flowable.getPlainText()
                key="toc-%s-%s"%(self.page, re.sub(r"[^a-zA-Z0-9]+","-",txt)[:40])
                self.canv.bookmarkPage(key)
                self.notify("TOCEntry",(level,txt,self.page,key))
    def footer(canvas,doc):
        canvas.saveState()
        canvas.setStrokeColor(colors.HexColor("#D5DFEA")); canvas.line(18*mm,16*mm,192*mm,16*mm)
        canvas.setFont("Helvetica",8); canvas.setFillColor(colors.HexColor("#667085"))
        canvas.drawString(18*mm,10*mm,"TekXAI Tracker | CS02310 | Section 7W")
        canvas.drawRightString(192*mm,10*mm,f"Page {doc.page}")
        canvas.restoreState()
    frame=Frame(18*mm,22*mm,174*mm,255*mm,id="normal")
    doc=Doc(str(pdf),pagesize=A4,title="TekXAI Tracker Project Document",author="CS02310 Team")
    doc.addPageTemplates([PageTemplate(id="main",frames=frame,onPage=footer)])
    story=[]
    story += [Spacer(1,8*mm),RLImage(str(logo),width=38*mm,height=38*mm),Spacer(1,7*mm),
      Paragraph("TekXAI Tracker",styles["Cover"]),
      Paragraph("Employee Management and HR Tracking Android Application",styles["Sub"]),
      Spacer(1,9*mm),
      Paragraph("<b>University of Lahore</b><br/>Faculty of Information Technology<br/>Department of Software Engineering",styles["Sub"]),
      Spacer(1,5*mm),Paragraph("<b>Mobile Application Development (CS02310)</b><br/>BS Software Engineering • Fall 2026 • 7th Semester • Section 7W",styles["Sub"]),
      Spacer(1,8*mm)]
    team_data=[["Team Member","SAP ID"]]+[[n,i] for n,i in TEAM]
    t=Table(team_data,colWidths=[105*mm,45*mm],hAlign="CENTER")
    t.setStyle(TableStyle([("BACKGROUND",(0,0),(-1,0),colors.HexColor("#162B4D")),("TEXTCOLOR",(0,0),(-1,0),colors.white),("FONTNAME",(0,0),(-1,0),"Helvetica-Bold"),("GRID",(0,0),(-1,-1),.5,colors.HexColor("#C8D2DF")),("PADDING",(0,0),(-1,-1),7),("BACKGROUND",(0,1),(-1,-1),colors.HexColor("#F1F5FA"))]))
    story += [t,Spacer(1,6*mm),Paragraph(f"<b>Instructor:</b> {INSTRUCTOR}",styles["Sub"]),
      Spacer(1,5*mm),Paragraph(f"<b>GitHub Repository:</b><br/><link href='{REPO}' color='#2563B4'>{REPO}</link>",styles["Sub"]),
      Spacer(1,8*mm),Paragraph("Application ID: com.tekxai.tracker • Minimum Android API: 24 • Language: Java",styles["Smallx"]),PageBreak()]
    story += [Paragraph("Table of Contents",styles["H1x"])]
    toc=TableOfContents(); toc.levelStyles=[ParagraphStyle(name="TOC0",fontName="Helvetica-Bold",fontSize=10,leading=16,leftIndent=0),ParagraphStyle(name="TOC1",fontName="Helvetica",fontSize=8.5,leading=12,leftIndent=16)]
    story += [toc,PageBreak()]
    def h1(x): story.append(Paragraph(x,styles["H1x"]))
    def h2(x): story.append(Paragraph(x,styles["H2x"]))
    def p(x): story.append(Paragraph(x,styles["Bodyx"]))
    def bullets(items):
        for x in items: story.append(Paragraph("• "+x,styles["Bodyx"]))
    def table(rows,widths=None):
        data=[[Paragraph(str(c),styles["Smallx"]) for c in row] for row in rows]
        tb=Table(data,colWidths=widths,repeatRows=1,hAlign="LEFT")
        tb.setStyle(TableStyle([("BACKGROUND",(0,0),(-1,0),colors.HexColor("#E8EFF8")),("FONTNAME",(0,0),(-1,0),"Helvetica-Bold"),("GRID",(0,0),(-1,-1),.35,colors.HexColor("#C8D2DF")),("VALIGN",(0,0),(-1,-1),"TOP"),("LEFTPADDING",(0,0),(-1,-1),5),("RIGHTPADDING",(0,0),(-1,-1),5),("TOPPADDING",(0,0),(-1,-1),5),("BOTTOMPADDING",(0,0),(-1,-1),5)]))
        story.append(tb); story.append(Spacer(1,5))
    h1("1. Title")
    p("TekXAI Tracker is a native Android employee-management application for attendance, timesheets, daily reports, leave requests and HR documents. Course: Mobile Application Development (CS02310), BS Software Engineering, Fall 2026, 7th Semester, Section 7W. University: The University of Lahore, Faculty of Information Technology, Department of Software Engineering.")
    table([["Team Member","SAP ID"]]+[[n,i] for n,i in TEAM])
    p(f"Instructor: {INSTRUCTOR}. GitHub: <link href='{REPO}' color='#2563B4'>{REPO}</link>. App ID: com.tekxai.tracker.")
    h1("2. Introduction")
    p("Small organizations need a dependable way to record employee attendance, working hours, daily work and leave. Paper records and disconnected spreadsheets make it difficult to maintain consistent records and review employee requests. TekXAI Tracker combines these workflows in one Android application.")
    p("Employees can register, log in, record attendance and breaks, review timesheets, submit daily agendas and reports, request leave and view HR documents. Administrators can review team activity and leave requests. Android provides convenient mobile access, reminders and persistent local storage.")
    p("The application uses SQLite for operational tracker data, SharedPreferences for session and interface preferences, Firebase Authentication for cloud accounts, Cloud Firestore for employee profiles and Firebase Realtime Database for account activity events.")
    h1("3. Aim of Project")
    p("To develop a complete native Android employee-management application that streamlines attendance, timesheet, daily reporting and leave-management workflows through persistent local storage and Firebase-backed account services. The system provides employees and administrators with a connected mobile interface to record, review and manage workplace information.")
    h1("4. Objectives of Project")
    bullets(["Develop a connected Android workflow from animated splash screen to login, navigation and logout.",
      "Implement validated employee registration and login with Firebase Authentication.",
      "Store attendance, break, report, leave and HR-document records in SQLite.",
      "Provide leave request Create, Read, Update and Delete operations with validation and delete confirmation.",
      "Integrate Firestore employee-profile CRUD and live snapshot updates.",
      "Record sign-up, login and logout activity in user-scoped Realtime Database paths.",
      "Display records through RecyclerView-based lists and administrator views.",
      "Save session and user preferences with SharedPreferences and provide reminders and PDF export."])
    h1("5. Scope of Project")
    h2("In scope")
    bullets(["Animated splash and custom launcher icon; Firebase email/password Sign Up, Login and Logout.",
      "Main activity with five fragments: Dashboard, Timesheet, Reports, Documents and Profile.",
      "Attendance check-in/check-out, break tracking, timesheet calculations and weekly/monthly views.",
      "Daily agenda and work-report submission/history; leave request create/view/edit/delete and admin approval/rejection.",
      "HR documents, profile/settings, dark mode, reminders, Firestore profile operations and Realtime Database activity logging."])
    h2("Out of scope")
    bullets(["Payroll and salary disbursement; biometric hardware integration; enterprise multi-tenant administration; guaranteed offline synchronization of Firebase data."])
    h2("Users, platform and limitations")
    p("Target users are employees and managers/administrators. Minimum Android API is 24; compile/target SDK is 34. The app is written in Java with XML/Material UI. SQLite stores local records; SharedPreferences stores session/preferences; Firebase Authentication, Firestore and Realtime Database provide cloud services.")
    p("The project owner confirms that the in-app Admin Portal displays all employee accounts. This must not be confused with direct Firestore access, whose supplied rules and profile query remain UID-scoped. Firebase configuration must be supplied for the intended project. Realtime Database event persistence and all runtime workflows require final device verification.")
    h1("6. Use Cases")
    h2("Use case diagram")
    story += [RLImage(str(usecase_img),width=174*mm,height=95*mm),Paragraph("Figure: Actors and primary TekXAI Tracker use cases. Firebase services are external systems used by the app.",styles["Captionx"])]
    usecases=[
      ("Register","Actor: New employee. Precondition: Firebase is configured. Flow: enter name, email, password and department; app validates; Firebase Authentication creates the account; Firestore profile is saved and SIGN_UP activity logging is attempted. Alternate: invalid fields or cloud failure produce error feedback. Postcondition: account/profile exist when their respective writes succeed."),
      ("Login / Logout","Actor: Employee. Precondition: demo or Firebase account exists. Flow: enter credentials; app checks demo path or Firebase Auth; cloud login reads profile; session is saved; logout clears session and signs out Firebase. Alternate: invalid credentials or missing profile show an error. Postcondition: session state reflects login/logout."),
      ("Record Attendance","Actor: Logged-in employee. Flow: open Dashboard; tap Check In; timestamp is stored in SQLite; employee can manage breaks and check out. Duplicate daily check-in reuses existing attendance. Postcondition: record appears in Timesheet."),
      ("Submit Daily Report","Actor: Employee. Flow: submit agenda; later enter summary and activities; app validates and stores report in SQLite; Toast confirms. Empty required text is rejected. Postcondition: report appears in history."),
      ("Manage Leave Request (CRUD)","Actor: Employee. Flow: create request with type, date range and reason; read requests in RecyclerView; pass selected pending request via Intent extras to LeaveEditActivity for update; delete only after AlertDialog confirmation. Approved/rejected requests cannot be changed by employee. Postcondition: SQLite list refreshes."),
      ("Administer Leave","Actor: Administrator. Flow: view pending-first list; approve or reject; app updates SQLite status and refreshes. Empty state is shown when no requests exist."),
      ("Manage Cloud Profile","Actor: Authenticated employee. Flow: live read of own profile; create/update name and department; delete own profile after confirmation. Firestore rules remain UID-scoped.")
    ]
    for name,desc in usecases:
        h2(name); p(desc)
    h1("7. Complete Architecture Diagram")
    story += [RLImage(str(arch_img),width=174*mm,height=95*mm),Paragraph("Figure: Layered app architecture and data flow between screens, logic and storage.",styles["Captionx"])]
    p("Activities manage app entry, authentication, main navigation, leave requests and cloud profiles. MainActivity hosts five fragments using BottomNavigationView. XML layouts and Material components define the UI; RecyclerView adapters and ViewHolders render records. Model classes represent User, Attendance, Report, Leave and HrDocument. DatabaseHelper manages SQLite. SessionManager wraps SharedPreferences. CloudProfileRepository manages Firestore profile CRUD and live listening. RealtimeActivityLogger records account events. Utilities handle time calculations, reminders, notifications and PDF generation.")
    table([["Entity / store","Main fields / purpose"],["users (SQLite)","id, name, email, password placeholder/demo, role, department, shift_name, shift_start, shift_end"],["attendance (SQLite)","id, user_id, date, check_in, check_out, break_ms, break_start, idle_ms"],["reports (SQLite)","id, user_id, date, agenda, notes, activities, hours_ms, status"],["leaves (SQLite)","id, user_id, start_date, end_date, type, reason, status"],["documents (SQLite)","id, title, category, content"],["employee_profiles (Firestore)","uid, name, email, role, department, updatedAt"],["activity_logs (Realtime Database)","event, details, createdAt"],["SharedPreferences","user_id, dark_mode, reminders"]])
    h1("8. Screenshots of the Project")
    p("The following figures reproduce the application screenshots stored in the project repository. Captions use screen-specific visible text where it is decisive; otherwise, the image is labelled neutrally instead of being incorrectly described as an authentication screen.")
    if not screens:
        p("No screenshot files were found in the Screenshots directory.")
    for i,sp in enumerate(screens,1):
        try:
            im=Image.open(sp); im.thumbnail((1000,1300))
            tmp=ROOT/"_tmp_screen.jpg"; im.convert("RGB").save(tmp,quality=82)
            story += [Spacer(1,3),RLImage(str(tmp),width=min(140*mm,im.width*0.15*mm),height=min(190*mm,im.height*0.15*mm),kind="proportional"),
                      Paragraph(f"Figure {i}. {screen_caption(sp)}. The image shows the captured interface and its visible controls in the submitted application.",styles["Captionx"]),PageBreak()]
        except Exception:
            p(f"Figure {i}: {sp.name} (image could not be embedded).")
    class NumberedCanvas:
        pass
    doc.multiBuild(story)
    try: (ROOT/"_tmp_screen.jpg").unlink()
    except: pass
    return pdf

def make_ppt(screens,usecase_img,arch_img,logo):
    prs=Presentation(); prs.slide_width=Inches(13.333); prs.slide_height=Inches(7.5)
    blank=prs.slide_layouts[6]
    def rgb(t): return RGBColor(*t)
    def text(slide,x,y,w,h,txt,size=18,color=DARK,bold=False,align=PP_ALIGN.LEFT):
        tb=slide.shapes.add_textbox(Inches(x),Inches(y),Inches(w),Inches(h))
        tf=tb.text_frame; tf.clear(); tf.word_wrap=True
        for i,line in enumerate(str(txt).split("\n")):
            para=tf.paragraphs[0] if i==0 else tf.add_paragraph()
            para.text=line; para.font.size=Pt(size); para.font.bold=bold; para.font.color.rgb=rgb(color); para.alignment=align
        return tb
    def rect(slide,x,y,w,h,fill=PALE,line=BLUE,shape=MSO_SHAPE.ROUNDED_RECTANGLE):
        sh=slide.shapes.add_shape(shape,Inches(x),Inches(y),Inches(w),Inches(h))
        sh.fill.solid(); sh.fill.fore_color.rgb=rgb(fill); sh.line.color.rgb=rgb(line); return sh
    def base(title,sub=None):
        s=prs.slides.add_slide(blank)
        s.background.fill.solid(); s.background.fill.fore_color.rgb=rgb(WHITE)
        rect(s,0,0,13.333,.18,NAVY,NAVY,MSO_SHAPE.RECTANGLE)
        text(s,.55,.35,12.2,.5,title,25,NAVY,True)
        if sub: text(s,.58,.92,12,.35,sub,11,GREY)
        text(s,.55,7.15,12.1,.2,"TekXAI Tracker • CS02310 • Section 7W",8,GREY)
        return s
    def bullets_slide(title,items,sub=None):
        s=base(title,sub)
        y=1.55
        for item in items:
            rect(s,.75,y,.14,.14,CYAN,CYAN,MSO_SHAPE.OVAL)
            text(s,1.05,y-.08,11.3,.55,item,17,DARK)
            y+=.85
        return s
    # 1
    s=prs.slides.add_slide(blank); s.background.fill.solid(); s.background.fill.fore_color.rgb=rgb(NAVY)
    s.shapes.add_picture(str(logo),Inches(5.6),Inches(.45),height=Inches(1.55))
    text(s,.8,2.25,11.7,.65,"TekXAI Tracker",34,WHITE,True,PP_ALIGN.CENTER)
    text(s,.8,3.0,11.7,.45,"Employee Management & HR Tracking Android Application",18,(190,220,245),False,PP_ALIGN.CENTER)
    text(s,1.0,3.8,11.3,.6,"The University of Lahore • Faculty of Information Technology\nDepartment of Software Engineering",14,WHITE,False,PP_ALIGN.CENTER)
    text(s,1.0,4.65,11.3,.4,"Mobile Application Development (CS02310) • Fall 2026 • Section 7W",14,WHITE,False,PP_ALIGN.CENTER)
    text(s,1.0,5.2,11.3,.9,"\n".join(f"{n} — SAP {i}" for n,i in TEAM),13,WHITE,False,PP_ALIGN.CENTER)
    text(s,1.0,6.25,11.3,.35,f"Instructor: {INSTRUCTOR}",11,(190,220,245),False,PP_ALIGN.CENTER)
    text(s,1.0,6.65,11.3,.3,REPO,10,(140,205,245),False,PP_ALIGN.CENTER)
    bullets_slide("2. Presentation Outline",["Introduction, aim, objectives and scope","Use cases and complete application architecture","Tools, technologies, database design and CRUD","Lab 1–12 mapping, screenshots, GitHub and learning outcomes"])
    bullets_slide("3. Introduction",["Problem: employee attendance, daily work and leave data can become fragmented across paper and spreadsheets.","Solution: one Android app for attendance, timesheets, reports, leave and HR documents.","Users: employees and managers/administrators.","Mobile delivery supports quick entry, review, reminders and persistent records."])
    bullets_slide("4. Aim of Project",["Develop a native Android employee-management app that connects attendance, timesheet, daily reporting and leave workflows.","Use persistent SQLite storage and Firebase-backed account/profile services.","Provide a consistent mobile interface for employees and administrators."])
    bullets_slide("5. Objectives",["Develop a connected splash-to-logout Android flow.","Implement Firebase email/password authentication and profile management.","Store attendance, reports and leave records persistently in SQLite.","Provide leave CRUD with validation and delete confirmation.","Integrate Firestore live profiles and Realtime Database activity logs.","Display data in RecyclerViews and save preferences with SharedPreferences."])
    bullets_slide("6. Scope of Project",["In scope: attendance, breaks, timesheets, daily reports, leave CRUD/approvals, HR documents, profile settings, reminders and PDF export.","Out of scope: payroll, biometric hardware, enterprise multi-tenant administration and guaranteed offline cloud sync.","Platform: Java, Android API 24 minimum, compile/target SDK 34.","Storage: SQLite, SharedPreferences, Firebase Authentication, Firestore and Realtime Database."])
    s=base("7. Use Case Diagram","Actors and primary user interactions")
    s.shapes.add_picture(str(usecase_img),Inches(.6),Inches(1.35),width=Inches(12.1),height=Inches(5.5))
    s=base("8. Use Case Descriptions","Three key workflows")
    cols=[("Register / Login","Validate form fields; create/sign in with Firebase Authentication; store/read employee profile; persist local session and log account activity."),("Leave CRUD","Create a request; view request list; pass selected pending request to edit screen with Intent extras; update or delete after confirmation."),("Admin Review","View pending-first leave queue; approve/reject request; SQLite status is updated and list refreshes.")]
    for i,(a,b) in enumerate(cols):
        x=.7+i*4.2; rect(s,x,1.65,3.8,4.5,PALE,BLUE); text(s,x+.25,1.95,3.3,.5,a,19,NAVY,True); text(s,x+.25,2.7,3.3,3.1,b,15,DARK)
    s=base("9. Complete Architecture Diagram","Presentation, domain, persistence and cloud services")
    s.shapes.add_picture(str(arch_img),Inches(.55),Inches(1.3),width=Inches(12.2),height=Inches(5.6))
    bullets_slide("10. Tools and Technologies",["Language: Java • IDE: Android Studio • UI: XML, AndroidX and Material Components.","Lists: RecyclerView, adapters, ViewHolders and MaterialCardView.","Local persistence: SQLiteOpenHelper; preferences: SharedPreferences.","Cloud: Firebase Authentication, Cloud Firestore and Firebase Realtime Database.","Utilities: Glide, notifications/reminders, PDF generation and Gradle."])
    bullets_slide("11. Lab Coverage — Labs 1 to 12",["Labs 1–2: Java OOP models, constructors/accessors, collections and data mapping.","Labs 3–4: XML controls, listeners, validation, Toasts, Glide images, Intents, lifecycle refresh and wave UI.","Labs 5–6: Animated splash, custom icon, validated Firebase sign-up/login, Intent extras, BottomNavigationView and five fragments.","Labs 7–8: RecyclerView, Adapter/ViewHolder, MaterialCardView, ScrollView and SharedPreferences.","Labs 9–10: Realtime Database activity events; Firestore profile writes/reads and addSnapshotListener.","Labs 11–12: Firebase Authentication and startup session check; Firestore profile CRUD/filter plus SQLite leave CRUD."])
    bullets_slide("12. Database Design",["SQLite users: id, name, email, role, department and shift fields.","SQLite attendance: user_id, date, check_in, check_out, break_ms, break_start and idle_ms.","SQLite reports: user_id, date, agenda, notes, activities, hours_ms and status.","SQLite leaves: user_id, start_date, end_date, type, reason and status.","Firestore employee_profiles: uid, name, email, role, department, updatedAt.","Realtime Database activity_logs/{uid}: event, details and createdAt."])
    bullets_slide("13. CRUD Operations",["Create: employee submits leave type, date range and reason; app validates and inserts into SQLite.","Read: employee sees their leave requests in a RecyclerView; empty state is shown when no records exist.","Update: selected pending request is passed to LeaveEditActivity with Intent extras and saved after validation.","Delete: employee confirms in an AlertDialog; only their own pending request can be deleted.","Firestore profile CRUD is also implemented for the authenticated user's own profile."])
    # screenshots 14-17
    groups=[screens[0:5],screens[5:10],screens[10:14],screens[14:]]
    titles=["14. Application Screenshots — Captures 1–5","15. Application Screenshots — Captures 6–10","16. Application Screenshots — Captures 11–15","17. Application Screenshots — Captures 16–18"]
    for idx,group in enumerate(groups):
        s=base(titles[idx],"Actual repository screenshots, ordered by capture timestamp; captions use screen-specific OCR evidence.")
        for j,sp in enumerate(group):
            col=j%5; row=j//5; x=.55+col*2.55; y=1.45+row*2.65
            try:
                im=Image.open(sp); im.thumbnail((450,650)); tmp=ROOT/f"_slide_{idx}_{j}.jpg"; im.convert("RGB").save(tmp,quality=80)
                scale=min(2.0/im.width,4.55/im.height); iw=im.width*scale; ih=im.height*scale
                s.shapes.add_picture(str(tmp),Inches(x+(2.2-iw)/2),Inches(y),width=Inches(iw),height=Inches(ih))
                text(s,x,y+4.65,2.3,.38,f"Fig {idx*5+j+1}: {screen_caption(sp)}",7,GREY)
            except Exception:
                text(s,x,y,2.2,.4,sp.name,9,GREY)
    bullets_slide("18. GitHub Repository",["Public repository: "+REPO,"README includes app description, team/SAP details, screenshots, setup and lab mapping.","Source, Firebase rules, documentation and CI build workflow are maintained in the repository.","Current visible Git history is under one GitHub account; each teammate must add their own genuine contribution commits before hand-in."])
    bullets_slide("19. Challenges and Learning",["Separating local SQLite tracker records from Firebase account/profile services.","Diagnosing Realtime Database writes independently from account-creation success.","Keeping Firestore profile access UID-scoped while filtering names correctly.","Managing lifecycle refresh, preferences, notification permissions and persistent local records.","Automating build and packaging while keeping Firebase configuration and signing secrets out of Git."])
    bullets_slide("20. Conclusion and Q&A",["TekXAI Tracker combines employee attendance, timesheets, reports, leave requests and HR documents in one native Android app.","SQLite and SharedPreferences provide local persistence; Firebase provides authentication, cloud profiles and activity events.","Final demonstration must verify all runtime flows, Firebase logging, clean build and submission artifacts.","Thank you — Questions & Answers"])
    out=OUT/"CS02310_MAD_7W_TekXAITracker_Slides.pptx"
    prs.save(out)
    for f in ROOT.glob("_slide_*.jpg"):
        try:f.unlink()
        except:pass
    return out

if __name__=="__main__":
    screens=get_screenshots()
    usecase=ROOT/"_usecase_diagram.png"; arch=ROOT/"_architecture_diagram.png"; logo=ROOT/"_tekxai_cover_mark.png"
    make_diagram(usecase,False); make_diagram(arch,True); make_logo(logo)
    pdf=make_pdf(screens,usecase,arch,logo)
    ppt=make_ppt(screens,usecase,arch,logo)
    for f in (usecase,arch,logo):
        try:f.unlink()
        except:pass
    print(f"Created {pdf.name} and {ppt.name}; embedded {len(screens)} screenshot images.")
