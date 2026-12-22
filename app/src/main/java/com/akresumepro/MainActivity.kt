package com.akresumepro

import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.IOException

private val Navy = Color(0xFF17365D)
private val Ink = Color(0xFF20252B)
private val Muted = Color(0xFF667085)
private val Paper = Color(0xFFF4F6F9)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(244, 246, 249)
        window.navigationBarColor = android.graphics.Color.rgb(244, 246, 249)
        window.decorView.systemUiVisibility =
            android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
                android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        setContent {
            MaterialTheme(colorScheme = lightColorScheme(
                primary = Navy,
                onPrimary = Color.White,
                background = Paper,
                surface = Color.White,
                onSurface = Ink
            )) {
                ResumeBuilderScreen(
                    onExport = { uri, resume -> writeResumePdf(uri, resume) }
                )
            }
        }
    }

    private fun writeResumePdf(uri: android.net.Uri, resume: ResumeData) {
        val document = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 48f
        var pageNumber = 1
        var page = document.startPage(
            PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        )
        var canvas = page.canvas
        var y = 48f

        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(23, 54, 93)
            textSize = 23f
            typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val headlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(35, 42, 52)
            textSize = 10.5f
            typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val contactPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(80, 88, 98)
            textSize = 9f
            textAlign = Paint.Align.CENTER
        }
        val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(23, 54, 93)
            textSize = 10.5f
            typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(35, 39, 44)
            textSize = 9.2f
            typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL)
        }

        fun newPage() {
            document.finishPage(page)
            pageNumber++
            page = document.startPage(
                PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            )
            canvas = page.canvas
            y = 48f
        }

        fun ensureSpace(height: Float) {
            if (y + height > pageHeight - 42f) newPage()
        }

        fun centered(text: String, paint: Paint, gap: Float) {
            ensureSpace(gap + 4f)
            canvas.drawText(text, pageWidth / 2f, y, paint)
            y += gap
        }

        fun paragraph(text: String) {
            val clean = text.trim()
            if (clean.isEmpty()) return
            val maxWidth = pageWidth - margin * 2
            clean.split("\\n").forEach { sourceLine ->
                if (sourceLine.isBlank()) {
                    y += 4f
                } else {
                    var line = ""
                    sourceLine.trim().split(Regex("\\s+")).forEach { word ->
                        val candidate = if (line.isEmpty()) word else "$line $word"
                        if (bodyPaint.measureText(candidate) > maxWidth && line.isNotEmpty()) {
                            ensureSpace(13f)
                            canvas.drawText(line, margin, y, bodyPaint)
                            y += 13f
                            line = word
                        } else line = candidate
                    }
                    if (line.isNotEmpty()) {
                        ensureSpace(13f)
                        canvas.drawText(line, margin, y, bodyPaint)
                        y += 13f
                    }
                }
            }
            y += 4f
        }

        centered(resume.name.ifBlank { "YOUR NAME" }.uppercase(), namePaint, 27f)
        centered(resume.headline.ifBlank { "PROFESSIONAL HEADLINE" }.uppercase(), headlinePaint, 17f)
        centered(
            listOf(resume.location, resume.phone, resume.email)
                .filter { it.isNotBlank() }.joinToString(" | "),
            contactPaint, 22f
        )

        resume.sections.forEach { section ->
            if (section.second.isNotBlank()) {
                ensureSpace(28f)
                canvas.drawText(section.first.uppercase(), margin, y, headingPaint)
                y += 7f
                canvas.drawLine(margin, y, pageWidth - margin, y,
                    Paint().apply { color = android.graphics.Color.rgb(205, 213, 224); strokeWidth = 0.7f })
                y += 15f
                paragraph(section.second)
            }
        }

        document.finishPage(page)
        try {
            contentResolver.openOutputStream(uri)?.use { output -> document.writeTo(output) }
        } catch (_: IOException) {
            // The system document picker reports storage errors to the user.
        } finally {
            document.close()
        }
    }
}

private data class ResumeData(
    val name: String,
    val headline: String,
    val location: String,
    val phone: String,
    val email: String,
    val sections: List<Pair<String, String>>
)

@Composable
private fun ResumeBuilderScreen(onExport: (android.net.Uri, ResumeData) -> Unit) {
    var name by remember { mutableStateOf("ALOK KUMAR SHUKLA") }
    var headline by remember { mutableStateOf("RFP & PROPOSAL PROFESSIONAL | TECHNICAL WRITER") }
    var location by remember { mutableStateOf("Patna, Bihar, India") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("") }
    var upwork by remember { mutableStateOf("") }
    var competencies by remember { mutableStateOf("") }
    var freelance by remember { mutableStateOf("") }
    var analytical by remember { mutableStateOf("") }
    var education by remember { mutableStateOf("") }
    var certifications by remember { mutableStateOf("") }
    var technical by remember { mutableStateOf("") }
    var languages by remember { mutableStateOf("") }
    var showPreview by remember { mutableStateOf(false) }

    val sections = listOf(
        "PROFESSIONAL SUMMARY" to summary,
        "PROFESSIONAL EXPERIENCE" to experience,
        "UPWORK PLATFORM KNOWLEDGE" to upwork,
        "RFP & PROPOSAL CORE COMPETENCIES" to competencies,
        "UPWORK & FREELANCE BUSINESS SKILLS" to freelance,
        "SUPPORTING ANALYTICAL & TECHNOLOGY CAPABILITIES" to analytical,
        "EDUCATION" to education,
        "CERTIFICATIONS & TRAINING" to certifications,
        "ADDITIONAL TECHNICAL SKILLS" to technical,
        "LANGUAGES" to languages
    )
    val resume = ResumeData(name, headline, location, phone, email, sections)
    val createPdf = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri -> if (uri != null) onExport(uri, resume) }

    Surface(modifier = Modifier.fillMaxSize(), color = Paper) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("AKResumePro", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = Navy)
            Text("Build a clean, professional resume. Your details stay on this device.", color = Muted, fontSize = 13.sp)
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("PERSONAL DETAILS", color = Navy, fontWeight = FontWeight.Bold)
                    ResumeField("Full name", name, { name = it })
                    ResumeField("Professional headline", headline, { headline = it })
                    ResumeField("Location", location, { location = it })
                    ResumeField("Phone number", phone, { phone = it })
                    ResumeField("Email address", email, { email = it })
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("RESUME CONTENT", color = Navy, fontWeight = FontWeight.Bold)
                    ResumeField("Professional summary", summary, { summary = it }, true)
                    ResumeField("Professional experience", experience, { experience = it }, true)
                    ResumeField("Upwork platform knowledge", upwork, { upwork = it }, true)
                    ResumeField("RFP & proposal core competencies", competencies, { competencies = it }, true)
                    ResumeField("Upwork & freelance business skills", freelance, { freelance = it }, true)
                    ResumeField("Analytical & technology capabilities", analytical, { analytical = it }, true)
                    ResumeField("Education", education, { education = it }, true)
                    ResumeField("Certifications & training", certifications, { certifications = it }, true)
                    ResumeField("Additional technical skills", technical, { technical = it }, true)
                    ResumeField("Languages", languages, { languages = it }, true)
                }
            }
            Button(
                onClick = { showPreview = !showPreview },
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (showPreview) "HIDE RESUME PREVIEW" else "PREVIEW RESUME") }

            if (showPreview) {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(name.ifBlank { "YOUR NAME" }, color = Navy, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Text(headline, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Text(listOf(location, phone, email).filter { it.isNotBlank() }.joinToString(" | "), color = Muted, fontSize = 10.sp)
                        Spacer(Modifier.height(4.dp))
                        sections.filter { it.second.isNotBlank() }.forEach { (heading, body) ->
                            Text(heading, color = Navy, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(body, color = Ink, fontSize = 12.sp)
                        }
                    }
                }
            }
            Button(
                onClick = { createPdf.launch((name.ifBlank { "Resume" }.replace(" ", "_")) + "_Resume.pdf") },
                modifier = Modifier.fillMaxWidth()
            ) { Text("DOWNLOAD PDF") }
            Text("No account • No cloud upload • No AI API • No subscription", color = Muted, fontSize = 11.sp)
            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun ResumeField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    multiline: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        minLines = if (multiline) 3 else 1,
        maxLines = if (multiline) 7 else 1
    )
}
