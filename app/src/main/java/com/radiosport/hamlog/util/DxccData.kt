package com.radiosport.hamlog.util

object DxccData {
    data class Entity(val prefix: String, val name: String, val cq: Int, val itu: Int, val cont: String)

    val list = listOf(
        Entity("3A","Monaco",14,28,"EU"), Entity("3B8","Mauritius",39,53,"AF"),
        Entity("3B9","Rodriguez I.",39,53,"AF"), Entity("3C","Equatorial Guinea",36,52,"AF"),
        Entity("3D2","Fiji Is.",28,56,"OC"), Entity("3V","Tunisia",33,37,"AF"),
        Entity("3W","Viet Nam",26,49,"AS"), Entity("3X","Guinea",35,46,"AF"),
        Entity("4J","Azerbaijan",21,29,"AS"), Entity("4L","Georgia",21,29,"AS"),
        Entity("4S","Sri Lanka",26,41,"AS"), Entity("4X","Israel",20,39,"AS"),
        Entity("5A","Libya",33,38,"AF"), Entity("5B","Cyprus",20,39,"AS"),
        Entity("5H","Tanzania",37,53,"AF"), Entity("5N","Nigeria",35,46,"AF"),
        Entity("5R","Madagascar",39,53,"AF"), Entity("5U","Niger",35,46,"AF"),
        Entity("5V","Togo",35,46,"AF"), Entity("5X","Uganda",36,48,"AF"),
        Entity("5Z","Kenya",37,48,"AF"), Entity("6W","Senegal",35,46,"AF"),
        Entity("7P","Lesotho",38,57,"AF"), Entity("7Q","Malawi",37,53,"AF"),
        Entity("7X","Algeria",33,37,"AF"), Entity("9A","Croatia",15,28,"EU"),
        Entity("9G","Ghana",35,46,"AF"), Entity("9H","Malta",15,28,"EU"),
        Entity("9J","Zambia",37,53,"AF"), Entity("9K","Kuwait",21,39,"AS"),
        Entity("9L","Sierra Leone",35,46,"AF"), Entity("9V","Singapore",28,54,"AS"),
        Entity("9Y","Trinidad & Tobago",8,11,"SA"), Entity("A2","Botswana",38,57,"AF"),
        Entity("A4","Oman",21,39,"AS"), Entity("A6","UAE",21,39,"AS"),
        Entity("A7","Qatar",21,39,"AS"), Entity("A9","Bahrain",21,39,"AS"),
        Entity("AP","Pakistan",21,41,"AS"), Entity("BV","Taiwan",24,44,"AS"),
        Entity("BY","China",24,44,"AS"), Entity("C5","The Gambia",35,46,"AF"),
        Entity("C9","Mozambique",37,53,"AF"), Entity("CE","Chile",12,14,"SA"),
        Entity("CM","Cuba",8,11,"NA"), Entity("CN","Morocco",33,37,"AF"),
        Entity("CP","Bolivia",10,14,"SA"), Entity("CT","Portugal",14,37,"EU"),
        Entity("CU","Azores",14,36,"EU"), Entity("CX","Uruguay",13,14,"SA"),
        Entity("D2","Angola",36,52,"AF"), Entity("D4","Cape Verde",35,46,"AF"),
        Entity("DL","Germany",14,28,"EU"), Entity("DU","Philippines",27,50,"OC"),
        Entity("EA","Spain",14,37,"EU"), Entity("EA8","Canary Is.",33,36,"AF"),
        Entity("EI","Ireland",14,27,"EU"), Entity("EK","Armenia",21,29,"AS"),
        Entity("EL","Liberia",35,46,"AF"), Entity("EP","Iran",21,40,"AS"),
        Entity("ER","Moldova",16,29,"EU"), Entity("ES","Estonia",15,29,"EU"),
        Entity("ET","Ethiopia",34,48,"AF"), Entity("EU","Belarus",16,29,"EU"),
        Entity("F","France",14,27,"EU"), Entity("G","England",14,27,"EU"),
        Entity("GM","Scotland",14,27,"EU"), Entity("GI","Northern Ireland",14,27,"EU"),
        Entity("GW","Wales",14,27,"EU"), Entity("HA","Hungary",15,28,"EU"),
        Entity("HB","Switzerland",14,28,"EU"), Entity("HK","Colombia",9,12,"SA"),
        Entity("HL","South Korea",25,44,"AS"), Entity("HP","Panama",7,11,"NA"),
        Entity("HS","Thailand",26,49,"AS"), Entity("HV","Vatican City",15,28,"EU"),
        Entity("HZ","Saudi Arabia",21,39,"AS"), Entity("I","Italy",15,28,"EU"),
        Entity("JA","Japan",25,45,"AS"), Entity("JT","Mongolia",23,32,"AS"),
        Entity("JY","Jordan",20,39,"AS"), Entity("K","United States",5,8,"NA"),
        Entity("KH6","Hawaii",31,61,"OC"), Entity("KL","Alaska",1,1,"NA"),
        Entity("KP2","US Virgin Is.",8,11,"NA"), Entity("KP4","Puerto Rico",8,11,"NA"),
        Entity("LA","Norway",14,18,"EU"), Entity("LU","Argentina",13,14,"SA"),
        Entity("LX","Luxembourg",14,27,"EU"), Entity("LY","Lithuania",15,29,"EU"),
        Entity("LZ","Bulgaria",20,28,"EU"), Entity("OA","Peru",10,12,"SA"),
        Entity("OE","Austria",15,28,"EU"), Entity("OH","Finland",18,29,"EU"),
        Entity("OK","Czech Republic",15,28,"EU"), Entity("OM","Slovak Republic",15,28,"EU"),
        Entity("ON","Belgium",14,27,"EU"), Entity("OX","Greenland",40,75,"NA"),
        Entity("OZ","Denmark",14,18,"EU"), Entity("P2","Papua New Guinea",28,51,"OC"),
        Entity("PA","Netherlands",14,27,"EU"), Entity("PY","Brazil",11,15,"SA"),
        Entity("S5","Slovenia",15,28,"EU"), Entity("SM","Sweden",14,18,"EU"),
        Entity("SP","Poland",15,28,"EU"), Entity("SU","Egypt",34,38,"AF"),
        Entity("SV","Greece",20,28,"EU"), Entity("T7","San Marino",15,28,"EU"),
        Entity("TF","Iceland",40,17,"EU"), Entity("TG","Guatemala",7,11,"NA"),
        Entity("TI","Costa Rica",7,11,"NA"), Entity("TJ","Cameroon",36,47,"AF"),
        Entity("TN","Congo",36,52,"AF"), Entity("TR","Gabon",36,52,"AF"),
        Entity("TT","Chad",34,47,"AF"), Entity("TY","Benin",35,46,"AF"),
        Entity("TZ","Mali",35,46,"AF"), Entity("UA","Russia (EU)",16,29,"EU"),
        Entity("UA9","Russia (Asia)",17,30,"AS"), Entity("UK","Uzbekistan",17,30,"AS"),
        Entity("UN","Kazakhstan",17,30,"AS"), Entity("UR","Ukraine",16,29,"EU"),
        Entity("V5","Namibia",38,57,"AF"), Entity("V7","Marshall Is.",31,65,"OC"),
        Entity("VE","Canada",4,3,"NA"), Entity("VK","Australia",29,55,"OC"),
        Entity("VP9","Bermuda",5,11,"NA"), Entity("VU","India",26,41,"AS"),
        Entity("XE","Mexico",6,10,"NA"), Entity("XT","Burkina Faso",35,46,"AF"),
        Entity("XU","Cambodia",26,49,"AS"), Entity("XW","Laos",26,49,"AS"),
        Entity("YA","Afghanistan",21,40,"AS"), Entity("YB","Indonesia",28,54,"OC"),
        Entity("YI","Iraq",21,39,"AS"), Entity("YK","Syria",20,39,"AS"),
        Entity("YL","Latvia",15,29,"EU"), Entity("YO","Romania",20,28,"EU"),
        Entity("YS","El Salvador",7,11,"NA"), Entity("YU","Serbia",15,28,"EU"),
        Entity("YV","Venezuela",9,12,"SA"), Entity("Z2","Zimbabwe",38,53,"AF"),
        Entity("ZA","Albania",15,28,"EU"), Entity("ZB","Gibraltar",14,37,"EU"),
        Entity("ZL","New Zealand",32,60,"OC"), Entity("ZP","Paraguay",11,14,"SA"),
        Entity("ZS","South Africa",38,57,"AF")
    )

    fun lookup(callsign: String): Entity? {
        val call = callsign.uppercase()
        // Try longest prefix first
        for (len in minOf(call.length, 5) downTo 1) {
            val prefix = call.take(len)
            val match = list.firstOrNull { it.prefix == prefix }
            if (match != null) return match
        }
        return null
    }
}

object WasStates {
    val all = listOf(
        "AL","AK","AZ","AR","CA","CO","CT","DE","FL","GA","HI","ID","IL","IN","IA",
        "KS","KY","LA","ME","MD","MA","MI","MN","MS","MO","MT","NE","NV","NH","NJ",
        "NM","NY","NC","ND","OH","OK","OR","PA","RI","SC","SD","TN","TX","UT","VT",
        "VA","WA","WV","WI","WY","DC"
    )
}
