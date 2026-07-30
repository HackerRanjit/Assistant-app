package com.example.assistant

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.random.Random

object OfflineKnowledgeEngine {

    fun answerQuery(rawQuery: String): String {
        val q = rawQuery.lowercase(Locale.getDefault()).trim()

        // 1. Time / Date queries
        if (q.contains("time") || q.contains("samay") || q.contains("kitne baje") || q.contains("baje hai")) {
            val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
            return "Abhi time hua hai ${sdf.format(Date())}."
        }
        if (q.contains("date") || q.contains("tarikh") || q.contains("aaj kya hai") || q.contains("aaj konsa din")) {
            val sdf = SimpleDateFormat("EEEE, d MMMM yyyy", Locale("hi", "IN"))
            val sdfEng = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.US)
            return "Aaj ki date hai ${sdfEng.format(Date())} (${sdf.format(Date())})."
        }

        // 2. Identity & Greetings
        if (q.contains("kaun ho") || q.contains("who are you") || q.contains("tumhara naam") || q.contains("your name")) {
            return "Main aapka offline voice assistant 'Mera Assistant' hoon. Main bina internet ke aapke saare kaam kar sakta hoon - alarm, notes, reminders, call aur swal-jawabi!"
        }
        if (q.contains("hello") || q.contains("namaste") || q.contains("hi") || q.contains("hey")) {
            return "Namaste! Main aapka assistant hoon. Bataiye main aapki kya madad kar sakta hoon?"
        }
        if (q.contains("kaise ho") || q.contains("how are you")) {
            return "Main bilkul badhiya hoon! Aap bataiye, aaj kya plan hai?"
        }
        if (q.contains("kya kar sakte") || q.contains("features") || q.contains("madad")) {
            return "Main offline work karta hoon! Main aapka alarm set kar sakta hoon, notes likh sakta hoon, reminders save kar sakta hoon, voice calling manage kar sakta hoon aur general knowledge ya math ka jawab de sakta hoon."
        }

        // 3. Math calculation solver
        val mathResult = solveMathExpression(q)
        if (mathResult != null) {
            return mathResult
        }

        // 4. General Knowledge & Science
        if (q.contains("bharat ki rajdhani") || q.contains("capital of india") || q.contains("india capital")) {
            return "Bharat (India) ki rajdhani New Delhi (Nayi Dilli) hai."
        }
        if (q.contains("pradhan mantri") || q.contains("prime minister of india") || q.contains("pm of india")) {
            return "Bharat ke Pradhan Mantri Shri Narendra Modi ji hain."
        }
        if (q.contains("rashtrapati") || q.contains("president of india")) {
            return "Bharat ki Rashtrapati Smt. Droupadi Murmu ji hain."
        }
        if (q.contains("currency of india") || q.contains("bharat ki currency") || q.contains("mudra")) {
            return "Bharat ki currency Bharatiya Rupee (INR - ₹) hai."
        }
        if (q.contains("suraj") || q.contains("sun") || q.contains("sun is a")) {
            return "Suraj humare solar system ke center mein ek giant star hai, jo hydrogen aur helium gas se bana hai."
        }
        if (q.contains("chand") || q.contains("moon")) {
            return "Chand Dharti (Earth) ka ekmatra natural satellite hai, jo lagbhag 384,400 km door hai."
        }
        if (q.contains("photosynthesis") || q.contains("prakash sanshleshan")) {
            return "Photosynthesis wo prakriya hai jisse paudhe suraj ki roshni, paani aur carbon dioxide ka upayog karke apna bhojan aur oxygen banate hain."
        }
        if (q.contains("water formula") || q.contains("paani ka formula")) {
            return "Paani (Water) ka chemical formula H2O hai - jisme 2 hydrogen aur 1 oxygen atom hota hai."
        }
        if (q.contains("gravity") || q.contains("gurutvakarshan")) {
            return "Gravity wo aakarshan bal (force) hai jo cheezon ko Dharti ke center ki taraf khinchta hai. Sir Isaac Newton ne iski khoj ki thi."
        }

        // 5. Quotes, Motivation & Stories
        if (q.contains("quote") || q.contains("suvichar") || q.contains("thought")) {
            val quotes = listOf(
                "Mihanat itni khamoshi se karo ki kamyabi shor macha de!",
                "Safar mein dhoop toh hogi, jo chal sako toh chalo. Sabhi hain bheed mein, tum bhi nikal sako toh chalo!",
                "Koshish karne walon ki kabhi haar nahi hoti!",
                "Aaj ka din naye avsar laaya hai. Positivity ke saath shuruat karein."
            )
            return quotes[Random.nextInt(quotes.size)]
        }
        if (q.contains("story") || q.contains("kahani")) {
            return "Ek baar ek kachhua aur khargosh ki race hui. Khargosh overconfidence mein so gaya, aur kachhua lagataar mehnat karke race jeet gaya. Moral: Consistency hi safalta ki kunji hai!"
        }
        if (q.contains("joke") || q.contains("chutkula")) {
            return "Teacher: Homework kyun nahi kiya?\nStudent: Sir, bijli chali gayi thi!\nTeacher: Toh mombatti jala lete?\nStudent: Sir matchbox nahi mila, kyunki wo mandir mein tha aur main bina nahaye mandir nahi jata!"
        }
        if (q.contains("health") || q.contains("sehat") || q.contains("tips")) {
            return "Health tip: Rozana kam se kam 8 glass paani piyein, 7-8 ghante ki acchi neend lein aur 30 minute physical activity zaroor karein!"
        }

        // Fallback friendly offline response
        return "Maine aapki baat suni: '$rawQuery'. Main iska offline answer taiyar kar raha hoon. Aap mujhse Alarm, Notes, Reminders, Calling ya Math swal bhi puch sakte hain!"
    }

    private fun solveMathExpression(q: String): String? {
        try {
            // Percent check: e.g. "15 percent of 1000" or "15% of 1000"
            val percentRegex = Regex("(\\d+(?:\\.\\d+)?)\\s*(?:percent|%)\\s*(?:of|ka)?\\s*(\\d+(?:\\.\\d+)?)")
            val percentMatch = percentRegex.find(q)
            if (percentMatch != null) {
                val p = percentMatch.groupValues[1].toDouble()
                val total = percentMatch.groupValues[2].toDouble()
                val ans = (p / 100.0) * total
                return "$total ka $p% hota hai = $ans"
            }

            // Simple operations: addition, subtraction, multiplication, division
            // e.g. "25 + 45" or "25 plus 45"
            val cleanStr = q.replace("plus", "+")
                .replace("jod", "+")
                .replace("minus", "-")
                .replace("ghatao", "-")
                .replace("into", "*")
                .replace("multiply", "*")
                .replace("guna", "*")
                .replace("x", "*")
                .replace("divide", "/")
                .replace("bhaag", "/")

            val opRegex = Regex("(\\d+(?:\\.\\d+)?)\\s*([+\\-*/])\\s*(\\d+(?:\\.\\d+)?)")
            val opMatch = opRegex.find(cleanStr)
            if (opMatch != null) {
                val num1 = opMatch.groupValues[1].toDouble()
                val op = opMatch.groupValues[2]
                val num2 = opMatch.groupValues[3].toDouble()

                val result = when (op) {
                    "+" -> num1 + num2
                    "-" -> num1 - num2
                    "*" -> num1 * num2
                    "/" -> if (num2 != 0.0) num1 / num2 else Double.NaN
                    else -> Double.NaN
                }

                if (!result.isNaN()) {
                    val formatted = if (result % 1.0 == 0.0) result.toLong().toString() else result.toString()
                    return "Hisab ke anusar: $num1 $op $num2 = $formatted"
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }
}
