package com.example.data.local

import com.example.model.*
import java.security.MessageDigest

object InitialData {

    fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    val defaultUsers = listOf(
        UserEntity(
            user_id = "U001",
            username = "admin",
            password_hash = hashPassword("admin123"),
            full_name = "Owner / Super Admin",
            role = "Super Admin",
            branch_id = "",
            is_active = true,
            created_at = "2026-01-01T00:00:00.000Z",
            updated_at = "2026-01-01T00:00:00.000Z"
        ),
        UserEntity(
            user_id = "U002",
            username = "manager1",
            password_hash = hashPassword("admin123"),
            full_name = "Branch 1 Manager",
            role = "Manager",
            branch_id = "B001",
            is_active = true,
            created_at = "2026-01-01T00:00:00.000Z",
            updated_at = "2026-01-01T00:00:00.000Z"
        ),
        UserEntity(
            user_id = "U003",
            username = "manager2",
            password_hash = hashPassword("admin123"),
            full_name = "Branch 2 Manager",
            role = "Manager",
            branch_id = "B002",
            is_active = true,
            created_at = "2026-01-01T00:00:00.000Z",
            updated_at = "2026-01-01T00:00:00.000Z"
        )
    )

    val defaultBranches = listOf(
        BranchEntity(
            branch_id = "B001",
            branch_code = "B001",
            branch_name = "Alaina's Mart-1",
            address = "Dhanmondi, Dhaka",
            phone = "+880 1711-000001",
            manager_name = "Branch 1 Manager",
            is_active = true,
            created_at = "2026-01-01T00:00:00.000Z",
            updated_at = "2026-01-01T00:00:00.000Z"
        ),
        BranchEntity(
            branch_id = "B002",
            branch_code = "B002",
            branch_name = "Alaina's Mart-2",
            address = "Mirpur 10, Dhaka",
            phone = "+880 1711-000002",
            manager_name = "Branch 2 Manager",
            is_active = true,
            created_at = "2026-01-01T00:00:00.000Z",
            updated_at = "2026-01-01T00:00:00.000Z"
        ),
        BranchEntity(
            branch_id = "B003",
            branch_code = "B003",
            branch_name = "Alaina's Mart-3",
            address = "Uttara Sector 7, Dhaka",
            phone = "+880 1711-000003",
            manager_name = "",
            is_active = true,
            created_at = "2026-01-01T00:00:00.000Z",
            updated_at = "2026-01-01T00:00:00.000Z"
        )
    )

    val defaultBrands = listOf("Samsung", "LG", "Singer", "Walton", "Vision", "Sony", "Konka", "Miyako", "Pigeon", "Philips", "RFL", "Nova", "Click")
        .mapIndexed { idx, name -> BrandEntity("BR_${idx + 1}", name, "", true) }

    val defaultCategories = listOf("TV", "Refrigerator", "Freezer", "AC", "Washing Machine", "Mobile", "Electronics", "Home Appliance", "Iron", "Mixer Grinder", "Blender", "Electric Kettle", "Rice Cooker", "Air Fryer", "Infrared Cooker", "Gas Stove", "Fan")
        .mapIndexed { idx, name -> CategoryEntity("CAT_${idx + 1}", name, "", true) }

    val defaultUnits = listOf("pcs", "box", "set", "unit", "kg")
        .mapIndexed { idx, name -> UnitEntity("U_${idx + 1}", name, name, true) }

    val defaultProducts = listOf(
        ProductEntity("P-IMPORT-001","IMP-001","","32Q10S","Vision 32Q10S 32'' QLED Google TV","Vision","TV","32Q10S","pcs",21373.0,33900.0,6,1,"2 Years","Vision BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-002","IMP-002","","43Q10S","Vision 43Q10S 43'' QLED Google TV","Vision","TV","43Q10S","pcs",29413.0,35900.0,3,1,"2 Years","Vision BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-003","IMP-003","","","Vision 43\" QLED Google TV 4K PQ6 Galaxy Plus","Vision","TV","","pcs",37164.0,43900.0,4,1,"2 Years","Vision BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-004","IMP-004","","RE-150","VISION Glass Door Chest Freezer RE-150 Liter Silver","Vision","Freezer","RE-150","pcs",23688.0,29000.0,3,1,"5 Years","Vision BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-005","IMP-005","","RE-150","VISION Glass Door Refrigerator RE-150 Liter Digital Mineral Flower","Vision","Refrigerator","RE-150","pcs",23328.0,29000.0,2,1,"10 Years","Vision BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-006","IMP-006","","RE-180","VISION Glass Door Refrigerator RE-180 Liter Mirror Iris","Vision","Refrigerator","RE-180","pcs",28440.0,35000.0,3,1,"10 Years","Vision BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-007","IMP-007","","RE-200","VISION Glass Door Refrigerator RE-200 Liter Mirror White Purple","Vision","Refrigerator","RE-200","pcs",29880.0,41500.0,2,1,"10 Years","Vision BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-008","IMP-008","","RE-200","VISION Glass Door Refrigerator RE-200 Liter Glass Door Blazing Lily","Vision","Refrigerator","RE-200","pcs",29160.0,40500.0,2,1,"10 Years","Vision BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-010","IMP-010","","RE-240","VISION Glass Door Refrigerator RE-240 Liter Mirror purple","Vision","Refrigerator","RE-240","pcs",31968.0,44400.0,2,1,"10 Years","Vision BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-011","IMP-011","","RE-262","VISION Glass Door Refrigerator RE-262 Liter white purple","Vision","Refrigerator","RE-262","pcs",33264.0,46200.0,3,1,"10 Years","Vision BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-013","IMP-013","","VIS-YPF-633","VISION Electronic Iron VIS-YPF-633 Multi-Color","Vision","Iron","VIS-YPF-633","pcs",862.0,1100.0,8,1,"1 Year","Vision BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-014","IMP-014","","VIS-DEI","VISION Electronic Iron 1200W with Overheat Protection VIS-DEI-005","Vision","Iron","VIS-DEI","pcs",1275.0,1700.0,5,1,"1 Year","Vision BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-016","IMP-016","","KK-CGD12","KONKA 3 in 1 Mixer Grinder KK-CGD12 (1200W)","Konka","Mixer Grinder","KK-CGD12","pcs",6000.0,7300.0,4,1,"1 Year","Konka BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-017","IMP-017","","","KONKA Master Chef Pro Mixer Grinder 4 Jar","Konka","Mixer Grinder","","pcs",6200.0,7500.0,3,1,"1 Year","Konka BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-018","IMP-018","","VIS-SBL-022","Vision Shredder Blender 1100W (VIS-SBL-022) Blue / Maroon","Vision","Blender","VIS-SBL-022","pcs",4810.0,6000.0,6,1,"1 Year","Vision BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-019","IMP-019","","VIS-SBL-021","Vision 850W Blender VIS-SBL-021 (Tufan)","Vision","Blender","VIS-SBL-021","pcs",4403.0,5500.0,5,1,"1 Year","Vision BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-020","IMP-020","","VIS-SBL-011","VISION 750W Blender VIS-SBL-011 Crushers","Vision","Blender","VIS-SBL-011","pcs",3737.0,4800.0,4,1,"1 Year","Vision BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-021","IMP-021","","","Konka Infrared Cooker 2200 Watt","Konka","Infrared Cooker","","pcs",4600.0,5500.0,5,1,"1 Year","Konka BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-022","IMP-022","","","KONKA KEKLW-185 Electric Kettle","Konka","Electric Kettle","","pcs",1615.0,2000.0,6,1,"1 Year","Konka BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-023","IMP-023","","MK-4180","Miyako 1.8 Liter Electric Kettle MK-4180 BS","Miyako","Electric Kettle","MK-4180","pcs",1850.0,2300.0,4,1,"1 Year","Miyako BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-024","IMP-024","","VIS-EK-005","VISION 1.8L Electric Kettle (Model VIS-EK-005)","Vision","Electric Kettle","VIS-EK-005","pcs",715.0,950.0,12,1,"1 Year","Vision BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-025","IMP-025","","MCM-P2512","Miyako 1.2 Liter Smart 3D Rice Cooker MCM-P2512","Miyako","Rice Cooker","MCM-P2512","pcs",2390.0,2900.0,5,1,"1 Year","Miyako BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-026","IMP-026","","ASL-1180","Miyako Rice Cooker ASL-1180-KND-ENVO","Miyako","Rice Cooker","ASL-1180","pcs",2450.0,2900.0,7,1,"1 Year","Miyako BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-027","IMP-027","","SAP-15045","Pigeon 4.2L Non-Stick Basket Digital Air Fryer","Pigeon","Air Fryer","SAP-15045","pcs",8700.0,10800.0,2,1,"1 Year","Pigeon BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-028","IMP-028","","NA110/09","Philips Airfryer 1000 Series 3.2L 1300W","Philips","Air Fryer","NA110/09","pcs",6500.0,8500.0,2,1,"2 Years","Philips BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-029","IMP-029","","","VISION Infrared Cooker 40A3 HiLife","Vision","Infrared Cooker","","pcs",3514.0,4500.0,14,1,"1 Year","Vision BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-030","IMP-030","","751248","VISION Infrared Cooker VSN-Flaming 2000W Touch Control","Vision","Infrared Cooker","751248","pcs",3200.0,4100.0,5,1,"1 Year","Vision BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-031","IMP-031","","REL-40-06","VISION Rice Cooker 1.8 L REL-40-06 SS Red (Double Pot)","Vision","Rice Cooker","REL-40-06","pcs",2122.0,2700.0,10,1,"1 Year","Vision BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-032","IMP-032","","REL-50-05","Vision 3.0 Liter Rice Cooker REL-50-05 SS Red (Double Pot)","Vision","Rice Cooker","REL-50-05","pcs",2605.0,3200.0,11,1,"1 Year","Vision BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-033","IMP-033","","","RFL Single Glass Gas Stove Rosee (Cylinder Gas)","RFL","Gas Stove","","pcs",2088.0,2500.0,4,1,"1 Year","RFL Group","Imported product list", "", true),
        ProductEntity("P-IMPORT-034","IMP-034","","","RFL Single Glass Gas Stove Silky (Cylinder Gas)","RFL","Gas Stove","","pcs",2088.0,2500.0,3,1,"1 Year","RFL Group","Imported product list", "", true),
        ProductEntity("P-IMPORT-035","IMP-035","","","RFL Double Teflon Coating Auto Gas Stove 2-06 TRB","RFL","Gas Stove","","pcs",4959.0,6500.0,4,1,"1 Year","RFL Group","Imported product list", "", true),
        ProductEntity("P-IMPORT-036","IMP-036","","BH21GN","RFL Built In Ceramic Gas Stoves BH 21GN","RFL","Gas Stove","BH21GN","pcs",8091.0,10300.0,3,1,"1 Year","RFL Group","Imported product list", "", true),
        ProductEntity("P-IMPORT-037","IMP-037","","","RFL Glazia Gas Stove Double Stove (Cylinder Gas)","RFL","Gas Stove","","pcs",4350.0,6500.0,3,1,"1 Year","RFL Group","Imported product list", "", true),
        ProductEntity("P-IMPORT-038","IMP-038","","859","NOVA Single Glass Auto Gas Stove-859","Nova","Gas Stove","859","pcs",2100.0,2600.0,2,1,"1 Year","Nova BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-039","IMP-039","","","CLICK Rechargeable Table Fan-14'' Blue USB","Click","Fan","","pcs",4462.0,5000.0,4,1,"6 Months","Click BD","Imported product list", "", true),
        ProductEntity("P-IMPORT-040","IMP-040","","","Click Crown Ceiling Fan 56'' White","Click","Fan","","pcs",3500.0,3990.0,3,1,"2 Years","Click BD","Imported product list", "", true)
    )

    val defaultCustomers = listOf(
        CustomerEntity(
            customer_id = "C001",
            customer_code = "C-1001",
            account_no = "AM01-001",
            name = "Md. Rafiqul Islam",
            phone = "01712345678",
            email = "rafiq@example.com",
            address = "Road 4, Dhanmondi, Dhaka",
            total_sales = 35000.0,
            total_paid = 20000.0,
            due_balance = 15000.0,
            is_active = true
        ),
        CustomerEntity(
            customer_id = "C002",
            customer_code = "C-1002",
            account_no = "AM01-002",
            name = "Tanvir Ahmed",
            phone = "01812345678",
            email = "tanvir@example.com",
            address = "Sector 11, Uttara, Dhaka",
            total_sales = 43900.0,
            total_paid = 43900.0,
            due_balance = 0.0,
            is_active = true
        ),
        CustomerEntity(
            customer_id = "C003",
            customer_code = "C-1003",
            account_no = "AM02-001",
            name = "Nusrat Jahan",
            phone = "01912345678",
            email = "nusrat@example.com",
            address = "Mirpur DOHS, Dhaka",
            total_sales = 29000.0,
            total_paid = 15000.0,
            due_balance = 14000.0,
            is_active = true
        )
    )
}
