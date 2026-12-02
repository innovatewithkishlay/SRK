package com.fixmate.app.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color

object Catalog {
    val cities = listOf("Lucknow", "Kanpur", "Varanasi", "Prayagraj", "Gorakhpur", "Agra", "Meerut", "Noida")

    val categories = listOf(
        Category("plumbing", "Plumbing", "नल / पाइप", Icons.Default.Plumbing, Color(0xFF0284C7), Color(0xFFE0F2FE)),
        Category("electrician", "Electrician", "बिजली", Icons.Default.ElectricalServices, Color(0xFFD97706), Color(0xFFFEF3C7)),
        Category("cleaning", "Cleaning", "सफ़ाई", Icons.Default.CleaningServices, Color(0xFF0D9488), Color(0xFFCCFBF1)),
        Category("carpentry", "Carpentry", "बढ़ई", Icons.Default.Carpenter, Color(0xFFB45309), Color(0xFFFFEDD5)),
        Category("painting", "Painting", "पेंट", Icons.Default.FormatPaint, Color(0xFFDB2777), Color(0xFFFCE7F3)),
        Category("ac", "AC Repair", "एसी", Icons.Default.AcUnit, Color(0xFF4F46E5), Color(0xFFEEF2FF)),
        Category("appliance", "Appliances", "मशीन", Icons.Default.Kitchen, Color(0xFF7C3AED), Color(0xFFEDE9FE)),
        Category("pest", "Pest Control", "कीड़े", Icons.Default.PestControl, Color(0xFF16A34A), Color(0xFFDCFCE7))
    )

    fun category(id: String) = categories.first { it.id == id }

    val services = listOf(
        Service(1, "plumbing", "Tap & Leak Repair", "Fix dripping taps, leaking pipes and loose fittings.", 199, "45 min", 4.7f, 1240, listOf("Leak diagnosis", "Washer / cartridge swap", "30-day service warranty")),
        Service(2, "plumbing", "Bathroom Fitting Install", "Geyser, basin, shower and commode installation.", 599, "90 min", 4.6f, 640, listOf("Fitting & sealing", "Pressure test", "Old fitting removal")),
        Service(3, "plumbing", "Drain & Tank Cleaning", "Choked drains cleared, overhead tank cleaned.", 449, "2 hrs", 4.5f, 530, listOf("Mechanical de-choking", "Tank scrub & wash", "Waste cleanup")),
        Service(4, "electrician", "Switch & Socket Repair", "Replace or repair switches, sockets and MCBs.", 149, "30 min", 4.8f, 2210, listOf("Safety check", "Part replacement", "Short-circuit test")),
        Service(5, "electrician", "Fan / Light Installation", "Ceiling fan, tube-light and chandelier fitting.", 249, "45 min", 4.7f, 1580, listOf("Mounting & wiring", "Regulator setup", "Test run")),
        Service(6, "electrician", "Inverter & Wiring Check", "Full-house load audit, inverter and earthing check.", 699, "2 hrs", 4.6f, 410, listOf("Load audit", "Earthing check", "Report with fixes")),
        Service(7, "cleaning", "Full Home Deep Cleaning", "Top-to-bottom cleaning for a 2-3 BHK home.", 1999, "5 hrs", 4.8f, 980, listOf("Floors & walls", "Kitchen degrease", "Bathrooms scrubbed")),
        Service(8, "cleaning", "Bathroom Deep Clean", "Stain, tile and fitting scrub-down.", 399, "1.5 hrs", 4.7f, 1320, listOf("Tile & grout", "Fittings polish", "Disinfection")),
        Service(9, "cleaning", "Kitchen Deep Clean", "Chimney, slab, cabinets and appliances.", 799, "3 hrs", 4.7f, 760, listOf("Chimney exterior", "Cabinet wipe", "Slab degrease")),
        Service(10, "carpentry", "Furniture Repair & Assembly", "Beds, wardrobes, tables - repair or assemble.", 349, "1 hr", 4.6f, 870, listOf("Tools included", "Hinge & drawer fix", "Polish touch-up")),
        Service(11, "carpentry", "Door & Lock Repair", "Door alignment, lock and latch replacement.", 299, "45 min", 4.5f, 690, listOf("Alignment", "Lock replacement", "Lubrication")),
        Service(12, "painting", "Room Painting (per room)", "Smooth wall painting with premium emulsion.", 2999, "1 day", 4.6f, 450, listOf("Wall putty prep", "2 coats emulsion", "Furniture covering")),
        Service(13, "painting", "Waterproofing & Seepage", "Terrace and wall damp-proof treatment.", 1499, "4 hrs", 4.4f, 220, listOf("Crack filling", "Waterproof coat", "1-year guarantee")),
        Service(14, "ac", "AC Service (Split / Window)", "Jet-pump cleaning, filter wash and gas check.", 499, "1 hr", 4.8f, 3120, listOf("Jet-pump wash", "Filter clean", "Cooling test")),
        Service(15, "ac", "AC Gas Refill & Repair", "Gas top-up, leak fix and PCB diagnosis.", 1599, "2 hrs", 4.6f, 880, listOf("Leak test", "Gas refill", "90-day warranty")),
        Service(16, "appliance", "Washing Machine Repair", "Front and top-load machine diagnosis and repair.", 349, "1 hr", 4.5f, 940, listOf("Diagnosis", "Spare part quote", "Test wash")),
        Service(17, "appliance", "Refrigerator Repair", "Cooling issues, gas and compressor checks.", 449, "1.5 hrs", 4.5f, 710, listOf("Cooling check", "Thermostat fix", "Door seal check")),
        Service(18, "pest", "Cockroach & Ant Control", "Gel + spray treatment for kitchen and rooms.", 699, "1.5 hrs", 4.7f, 1010, listOf("Odourless gel", "Child-safe spray", "45-day cover")),
        Service(19, "pest", "Termite Treatment", "Drill-fill anti-termite treatment for wood and walls.", 1999, "3 hrs", 4.6f, 330, listOf("Inspection", "Drill & fill", "1-year warranty"))
    )

    fun service(id: Int) = services.first { it.id == id }

    val pros = listOf(
        Pro(1, "Rohit Verma", "plumbing", "Lucknow", 4.8f, 412, 8, true, true),
        Pro(2, "Imran Khan", "plumbing", "Kanpur", 4.6f, 268, 5, true, false),
        Pro(3, "Suresh Patel", "electrician", "Lucknow", 4.9f, 530, 10, true, true),
        Pro(4, "Deepak Yadav", "electrician", "Varanasi", 4.5f, 190, 4, true, false),
        Pro(5, "Anita Devi", "cleaning", "Lucknow", 4.8f, 322, 6, true, true),
        Pro(6, "Karan Singh", "carpentry", "Prayagraj", 4.7f, 241, 7, true, false),
        Pro(7, "Vikram Joshi", "painting", "Gorakhpur", 4.6f, 133, 9, true, false),
        Pro(8, "Sanjay Gupta", "ac", "Lucknow", 4.8f, 604, 11, true, true),
        Pro(9, "Farhan Ali", "appliance", "Agra", 4.5f, 177, 5, true, false),
        Pro(10, "Rakesh Nair", "pest", "Meerut", 4.7f, 209, 6, true, false),
        Pro(11, "Manoj Tiwari", "plumbing", "Gorakhpur", 4.2f, 12, 3, false, false),
        Pro(12, "Pooja Mehra", "cleaning", "Noida", 4.4f, 8, 2, false, false)
    )

    val localities = listOf("Gomti Nagar", "Aliganj", "Indira Nagar", "Hazratganj", "Civil Lines", "Kakadeo", "Sigra", "Rajajipuram")
}
