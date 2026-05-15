package com.example.janaushadhi.data

import android.util.Log
import com.example.janaushadhi.data.local.MedicineEntity
import java.util.*

object MedicineDataGenerator {
    private const val TAG = "MedicineDataGenerator"

    fun generate1000Medicines(): List<MedicineEntity> {
        val medicines = mutableListOf<MedicineEntity>()
        val random = Random()
        
        try {
            val tabletBases = listOf(
                Triple("Dolo 650", "Paracetamol", "Fever"),
                Triple("Crocin", "Paracetamol", "Fever"),
                Triple("Azithral", "Azithromycin", "Antibiotics"),
                Triple("Zyrtec", "Cetirizine", "Allergy"),
                Triple("Metpure", "Metformin", "Diabetes"),
                Triple("Telma 40", "Telmisartan", "BP"),
                Triple("Pan 40", "Pantoprazole", "Gastric"),
                Triple("Combiflam", "Ibuprofen + Paracetamol", "Pain Relief"),
                Triple("Augmentin", "Amoxycillin + Clavulanic Acid", "Antibiotics"),
                Triple("Limcee", "Vitamin C", "Vitamin")
            )

            val translations = mapOf(
                "Dolo" to mapOf("hi" to "डोलो", "kn" to "ಡೋಲೋ", "te" to "డోలో", "ta" to "டோலோ"),
                "Crocin" to mapOf("hi" to "क्रोसीन", "kn" to "ಕ್ರೋಸಿನ್", "te" to "క్రోసిన్", "ta" to "குரோசின்"),
                "Paracetamol" to mapOf("hi" to "पैरासिटामोल", "kn" to "ಪ್ಯಾರಸಿಟಮಾಲ್", "te" to "పారాసెటమాల్", "ta" to "பாராசிட்டமால்"),
                "Azithral" to mapOf("hi" to "अजीथ्रल", "kn" to "ಅಜಿಥ್ರಲ್", "te" to "అజిత్రల్", "ta" to "அசித்ரல்"),
                "Azithromycin" to mapOf("hi" to "अजीथ्रोमाइसिन", "kn" to "ಅಜಿಥ್ರೊಮೈಸಿನ್", "te" to "అజిత్రోమైసిన్", "ta" to "அசித்ரோமைசின்"),
                "Metformin" to mapOf("hi" to "मेटफॉर्मिन", "kn" to "ಮೆಟ್‌ಫಾರ್ಮಿನ್", "te" to "మెట్‌ఫార్మిన్", "ta" to "மெட்ஃபோர்மின்"),
                "Fever" to mapOf("hi" to "बुखार", "kn" to "ಜ್ವರ", "te" to "జ్వరం", "ta" to "காய்ச்சல்"),
                "Diabetes" to mapOf("hi" to "मधुमेह", "kn" to "ಮಧುಮೇಹ", "te" to "మధుమేహం", "ta" to "ನೀರಿழிவு நோய்"),
                "BP" to mapOf("hi" to "बीपी", "kn" to "ಬಿಪಿ", "te" to "బీపీ", "ta" to "இரத்த அழுத்தம்"),
                "Antibiotics" to mapOf("hi" to "एंटीबायोटिक्स", "kn" to "ಪ್ರತಿಜೀವಕಗಳು", "te" to "యాంటీబయాటిక్స్", "ta" to "ஆன்டிபயாடிக்ส์"),
                "Gastric" to mapOf("hi" to "गैस्ट्रिक", "kn" to "ಗ್ಯಾಸ್ಟ್ರಿಕ್", "te" to "ಗ್ಯಾಸ್ಟ್ರಿಕ್", "ta" to "இரைப்பை"),
                "Allergy" to mapOf("hi" to "एलर्जी", "kn" to "ಅಲರ್ಜಿ", "te" to "అలెర్జీ", "ta" to "ஒவ்வாமை"),
                "Pain Relief" to mapOf("hi" to "दर्द निवारक", "kn" to "ನೋವು ನಿವಾರಕ", "te" to "నొప్పి నివారణ", "ta" to "வலி நிவாரணம்")
            )

            // Specifically add Dolo 650 as requested
            medicines.add(MedicineEntity(
                id = UUID.randomUUID().toString(),
                name = "Dolo 650",
                nameHi = "डोलो 650",
                nameKn = "ಡೋಲೋ 650",
                nameTe = "డోలో 650",
                nameTa = "டோலோ 650",
                genericName = "Paracetamol",
                genericNameHi = "पैरासिटामोल",
                genericNameKn = "ಪ್ಯಾರಸಿಟಮಾಲ್",
                genericNameTe = "పారాసెటమాల్",
                genericNameTa = "பாராசிட்டமால்",
                type = "Tablet",
                strength = "650mg",
                usage = "Used for treatment of Fever symptoms.",
                usageHi = "बुखार के लक्षणों के इलाज के लिए उपयोग किया जाता है।",
                usageKn = "ಜ್ವರ ಲಕ್ಷಣಗಳ ಚಿಕಿತ್ಸೆಗೆ ಬಳಸಲಾಗುತ್ತದೆ.",
                usageTe = "జ్వరం లక్షణాల చికిత్సకు ఉపయోగిస్తారు.",
                usageTa = "காய்ச்சல் அறிகுறிகளின் சிகிச்சைக்கு பயன்படுத்தப்படுகிறது.",
                dosage = "One tablet after food.",
                sideEffects = "May cause mild dizziness.",
                manufacturer = "Micro Labs Ltd",
                price = 22.0,
                brandedPrice = 120.0,
                availability = "In Stock",
                category = "Fever",
                isPopular = true
            ))

            for (base in tabletBases) {
                if (base.first == "Dolo 650") continue
                val strengths = listOf("250mg", "500mg")
                for (strength in strengths) {
                    medicines.add(createTablet("${base.first} $strength", base.second, strength, base.third, "Jan Aushadhi", random, true, translations))
                }
            }

            // Fill up to 100 with random data for demo
            while (medicines.size < 100) {
                val base = tabletBases[random.nextInt(tabletBases.size)]
                medicines.add(createTablet("${base.first} ${random.nextInt(1000)}", base.second, "500mg", base.third, "Pharma Co", random, false, translations))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate medicines data", e)
        }
        
        return medicines
    }

    private fun createTablet(
        name: String, 
        generic: String, 
        strength: String, 
        category: String, 
        manufacturer: String, 
        random: Random, 
        isGeneric: Boolean, 
        translations: Map<String, Map<String, String>>
    ): MedicineEntity {
        val price = if (isGeneric) 5.0 + random.nextDouble() * 30.0 else 50.0 + random.nextDouble() * 200.0
        val brandedPrice = if (isGeneric) price * (3 + random.nextInt(5)) else price
        
        val baseName = name.split(" ")[0]
        val genericBase = generic.split(" ")[0]

        return MedicineEntity(
            id = UUID.randomUUID().toString(),
            name = name,
            nameHi = "${translations[baseName]?.get("hi") ?: baseName} $strength",
            nameKn = "${translations[baseName]?.get("kn") ?: baseName} $strength",
            nameTe = "${translations[baseName]?.get("te") ?: baseName} $strength",
            nameTa = "${translations[baseName]?.get("ta") ?: baseName} $strength",
            genericName = generic,
            genericNameHi = translations[genericBase]?.get("hi") ?: genericBase,
            genericNameKn = translations[genericBase]?.get("kn") ?: genericBase,
            genericNameTe = translations[genericBase]?.get("te") ?: genericBase,
            genericNameTa = translations[genericBase]?.get("ta") ?: genericBase,
            type = "Tablet",
            strength = strength,
            usage = "Used for treatment of $category symptoms.",
            usageHi = "${translations[category]?.get("hi") ?: category} के लक्षणों के इलाज के लिए उपयोग किया जाता है।",
            usageKn = "${translations[category]?.get("kn") ?: category} ಲಕ್ಷಣಗಳ ಚಿಕಿತ್ಸೆಗೆ ಬಳಸಲಾಗುತ್ತದೆ.",
            usageTe = "${translations[category]?.get("te") ?: category} లక్షణాల చికిత్సకు ఉపయోగిస్తారు.",
            usageTa = "${translations[category]?.get("ta") ?: category} அறிகுறிகளின் சிகிச்சைக்கு பயன்படுத்தப்படுகிறது.",
            dosage = "One tablet after food.",
            sideEffects = "May cause mild dizziness.",
            manufacturer = manufacturer,
            price = Math.round(price * 100.0) / 100.0,
            brandedPrice = Math.round(brandedPrice * 100.0) / 100.0,
            availability = "In Stock",
            category = category,
            isPopular = random.nextInt(10) > 8
        )
    }
}
