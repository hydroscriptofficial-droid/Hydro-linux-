# Hydro Linux

**Hydro Linux** เป็นสภาพแวดล้อมเดสก์ท็อป Linux น้ำหนักเบาสำหรับ Android (APK) ออกแบบมาเพื่อใช้หน่วยความจำแบบ **On-Demand Allocation** (ใช้ RAM เท่าที่จำเป็น ~48–85 MB ในโหมดปกติ และล็อกเพดานสูงสุดไม่เกิน **4 GB / 4096 MB**)

## สถาปัตยกรรมหลัก
- **Hydro Core (`C++20`)**: ควบคุมเพดานหน่วยความจำสูงสุด `MAX_RAM_BYTES = 4 GiB` และรอบการทำงานของระบบ
- **Hydro Glass Compositor (`Android Choreographer`)**: แสดงผลหน้าต่างเดสก์ท็อปแนวนอน ล็อกเฟรมเรตปกติที่ **30 FPS** พร้อม Smooth Interpolation
- **On-Device `.deb` Package Loader**: เลือกไฟล์ `.deb` จากหน่วยความจำเครื่องและตรวจสอบส่วนหัว Debian Archive (`!<arch>\n`)

## ประวัติเวอร์ชัน (0.1.0 – 0.1.8)
- **v0.1.0**: Basic UI และตัวจำกัด RAM สูงสุดไม่เกิน 4GB
- **v0.1.1**: ปรับปรุงความสวยงาม UI (Hydro Ocean Gradient, Glassmorphism Cards, Bottom Dock)
- **v0.1.2**: เพิ่มอัตรารีเฟรชเป็น 40 FPS พร้อมตัววัดเฟรมเรต
- **v0.1.3**: เพิ่มปุ่มแอปจำลอง (Files, Terminal, Firefox)
- **v0.1.4**: เพิ่มตัววัดการใช้งาน CPU และ GPU แบบเรียลไทม์
- **v0.1.5**: เพิ่มหน้า Settings สำหรับปรับธีมและโหมดประหยัด RAM
- **v0.1.6**: ล็อกหน้า UI ปกติที่ 30 FPS พร้อมปรับความนุ่มนวล (Choreographer Smooth Lerp)
- **v0.1.7**: เพิ่มปุ่มเลือกไฟล์ `.deb` จากอุปกรณ์และระบบตรวจสอบไฟล์แพ็กเกจ
- **v0.1.8**: เพิ่มเอกสาร `README.md` อธิบาย Hydro Linux ครบชุด
