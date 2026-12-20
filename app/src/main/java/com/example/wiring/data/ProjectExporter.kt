package com.example.wiring.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.wiring.logic.BillCalculator
import com.example.wiring.logic.WiringCalculator
import com.example.wiring.model.AppLanguage
import com.example.wiring.model.BillEstimate
import com.example.wiring.model.LoadItem
import com.example.wiring.model.Room
import com.example.wiring.model.TariffConfig
import com.example.wiring.model.WiringPlan
import com.example.wiring.model.WiringRules
import com.example.wiring.ui.AppStrings
import java.io.File
import java.io.FileOutputStream

enum class ExportFormat {
    IMAGE_PNG,
    PDF
}

object ProjectExporter {

    private const val PAGE_WIDTH = 1080
    private const val MARGIN = 52f
    private const val CONTENT_WIDTH = PAGE_WIDTH - MARGIN * 2

    fun exportAndShare(
        context: Context,
        projectName: String,
        rooms: List<Room>,
        loads: List<LoadItem>,
        rules: WiringRules,
        tariff: TariffConfig,
        allowedLoadKw: Double?,
        optionalVatPercent: Double?,
        optionalDemandChargeTk: Double?,
        format: ExportFormat
    ): Result<File> = runCatching {
        val plan = WiringCalculator.calculate(loads, rules)
        val bill = BillCalculator.calculateBill(
            loads = loads,
            tariff = tariff,
            optionalVatPercent = optionalVatPercent,
            optionalDemandChargeTk = optionalDemandChargeTk
        )
        val baseTypeface = runCatching {
            ResourcesCompat.getFont(context, R.font.hind_siliguri)
        }.getOrNull() ?: Typeface.DEFAULT

        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = projectName.trim()
            .replace(Regex("[^a-zA-Z0-9\\u0980-\\u09FF]+"), "_")
            .trim('_')
            .ifBlank { "wireguide_project" }
            .take(40)
        val ts = System.currentTimeMillis()

        val lines = buildExportHeight(rooms, loads, bill, tariff, allowedLoadKw)
        val totalHeight = lines.coerceIn(1350, 4200)

        val file = when (format) {
            ExportFormat.IMAGE_PNG -> {
                val outFile = File(exportDir, "${safeName}_$ts.png")
                val bitmap = Bitmap.createBitmap(PAGE_WIDTH, totalHeight, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                drawSummarySheet(
                    canvas = canvas,
                    pageWidth = PAGE_WIDTH.toFloat(),
                    pageHeight = totalHeight.toFloat(),
                    typeface = baseTypeface,
                    projectName = projectName.ifBlank { "WireGuide BD Project" },
                    rooms = rooms,
                    loads = loads,
                    plan = plan,
                    bill = bill,
                    tariff = tariff,
                    allowedLoadKw = allowedLoadKw
                )
                FileOutputStream(outFile).use { stream ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 95, stream)
                }
                bitmap.recycle()
                outFile
            }

            ExportFormat.PDF -> {
                val outFile = File(exportDir, "${safeName}_$ts.pdf")
                val pdf = PdfDocument()
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, totalHeight, 1).create()
                val page = pdf.startPage(pageInfo)
                drawSummarySheet(
                    canvas = page.canvas,
                    pageWidth = PAGE_WIDTH.toFloat(),
                    pageHeight = totalHeight.toFloat(),
                    typeface = baseTypeface,
                    projectName = projectName.ifBlank { "WireGuide BD Project" },
                    rooms = rooms,
                    loads = loads,
                    plan = plan,
                    bill = bill,
                    tariff = tariff,
                    allowedLoadKw = allowedLoadKw
                )
                pdf.finishPage(page)
                FileOutputStream(outFile).use { stream ->
                    pdf.writeTo(stream)
                }
                pdf.close()
                outFile
            }
        }

        val mimeType = if (format == ExportFormat.PDF) "application/pdf" else "image/png"
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "WireGuide BD — ${projectName.ifBlank { "প্রজেক্ট রিপোর্ট" }}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(
            shareIntent,
            if (format == ExportFormat.PDF) "PDF শেয়ার করুন" else "ইমেজ শেয়ার করুন"
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
        file
    }

    private fun buildExportHeight(
        rooms: List<Room>,
        loads: List<LoadItem>,
        bill: BillEstimate,
        tariff: TariffConfig,
        allowedLoadKw: Double?
    ): Int {
        var h = 360 // header + summary metrics
        h += 70 + (rooms.size * 52) // room breakdown
        h += 70 + (loads.size * 48) // loads table
        h += 120 + (bill.slabCharges.size * 46) // bill breakdown
        if (bill.optionalMinTotalWithExtrasTk != null) h += 96
        if (allowedLoadKw != null) h += 52
        if (tariff.sources.isNotEmpty()) h += 60
        h += 240 // footer & warnings
        return h
    }

    private fun drawSummarySheet(
        canvas: Canvas,
        pageWidth: Float,
        pageHeight: Float,
        typeface: Typeface,
        projectName: String,
        rooms: List<Room>,
        loads: List<LoadItem>,
        plan: WiringPlan,
        bill: BillEstimate,
        tariff: TariffConfig,
        allowedLoadKw: Double?
    ) {
        val primaryColor = Color.parseColor("#075470")
        val primaryLight = Color.parseColor("#EAF4F8")
        val slateDark = Color.parseColor("#0F1D24")
        val slateMuted = Color.parseColor("#475569")
        val borderColor = Color.parseColor("#CBD5E1")
        val amberBg = Color.parseColor("#FEF3C7")
        val amberText = Color.parseColor("#92400E")
        val redBg = Color.parseColor("#FEE2E2")
        val redText = Color.parseColor("#991B1B")

        canvas.drawColor(Color.WHITE)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderColor
            strokeWidth = 2f
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 44f
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val subWhitePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D8EEF5")
            textSize = 24f
            this.typeface = typeface
        }
        val sectionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryColor
            textSize = 28f
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = slateDark
            textSize = 22f
            this.typeface = typeface
        }
        val bodyBoldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = slateDark
            textSize = 22f
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        val mutedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = slateMuted
            textSize = 20f
            this.typeface = typeface
        }

        // Header banner
        bgPaint.color = primaryColor
        canvas.drawRect(0f, 0f, pageWidth, 180f, bgPaint)
        canvas.drawText("WireGuide BD — প্রজেক্ট রিপোর্ট", MARGIN, 78f, titlePaint)
        canvas.drawText("প্রজেক্ট: $projectName", MARGIN, 122f, subWhitePaint)
        canvas.drawText("দাম হালনাগাদ: ${tariff.updatedDate}", MARGIN, 156f, subWhitePaint)

        var y = 216f

        // Top KPI strip
        val main = plan.mainLine
        val totalCurrentA = BillCalculator.calculateTotalCurrentA(
            main.totalConnectedWatts,
            plan.rulesUsed.supplyVoltageV
        )
        val badgeStatus = BillCalculator.evaluateLoadBadge(main.totalConnectedWatts, allowedLoadKw)
        val kpiRect = RectF(MARGIN, y, pageWidth - MARGIN, y + 120f)
        bgPaint.color = primaryLight
        canvas.drawRoundRect(kpiRect, 18f, 18f, bgPaint)

        val colW = CONTENT_WIDTH / 3f
        drawKpi(canvas, "মোট লোড", AppStrings.formatWatts(main.totalConnectedWatts), MARGIN + 24f, y + 48f, mutedPaint, bodyBoldPaint)
        drawKpi(canvas, "দৈনিক / মাসিক ইউনিট", "${AppStrings.formatKwh(bill.dailyKwh)} / ${AppStrings.formatUnits(bill.monthlyUnits)}", MARGIN + colW + 16f, y + 48f, mutedPaint, bodyBoldPaint)
        drawKpi(canvas, "মোট কারেন্ট (${plan.rulesUsed.supplyVoltageV}V)", AppStrings.formatAmps(totalCurrentA), MARGIN + colW * 2f + 16f, y + 48f, mutedPaint, bodyBoldPaint)
        y += 144f

        if (allowedLoadKw != null && allowedLoadKw > 0.0 && badgeStatus != null) {
            val statusText = when (badgeStatus.name) {
                "SAFE" -> "অনুমোদিত লোড ($allowedLoadKw kW): নিরাপদ"
                "NEAR_LIMIT" -> "অনুমোদিত লোড ($allowedLoadKw kW): সীমার কাছাকাছি"
                else -> "অনুমোদিত লোড ($allowedLoadKw kW): সীমা অতিক্রম!"
            }
            canvas.drawText(statusText, MARGIN, y + 20f, bodyBoldPaint)
            y += 42f
        }

        // Room totals
        val roomSummaries = BillCalculator.calculateRoomSummaries(rooms, loads)
        canvas.drawText("ঘর অনুযায়ী হিসাব", MARGIN, y + 30f, sectionPaint)
        y += 44f
        canvas.drawLine(MARGIN, y, pageWidth - MARGIN, y, linePaint)
        y += 28f
        roomSummaries.forEach { summary ->
            canvas.drawText(summary.room.displayName(AppLanguage.BN), MARGIN + 8f, y, bodyBoldPaint)
            canvas.drawText(
                "${AppStrings.formatWatts(summary.totalWatts)}   |   ${AppStrings.formatKwh(summary.dailyKwh)} / দিন",
                MARGIN + 360f,
                y,
                bodyPaint
            )
            y += 42f
        }
        y += 16f

        // Loads table
        canvas.drawText("লোড তালিকা ও দৈনিক ব্যবহার", MARGIN, y + 26f, sectionPaint)
        y += 40f
        canvas.drawLine(MARGIN, y, pageWidth - MARGIN, y, linePaint)
        y += 28f
        val roomMap = rooms.associateBy { it.id }
        loads.forEach { item ->
            val rName = roomMap[item.roomId]?.nameBn ?: "অন্যান্য"
            val label = "${item.displayName(AppLanguage.BN)} (${rName})"
            val clippedLabel = if (label.length > 34) label.take(33) + "…" else label
            canvas.drawText(clippedLabel, MARGIN + 8f, y, bodyPaint)
            canvas.drawText(
                "${item.wattageW}W × ${item.quantity} | ${AppStrings.formatHours(item.hoursPerDay)}ঘঃ | ${AppStrings.formatKwh(item.dailyKwh)}",
                MARGIN + 460f,
                y,
                mutedPaint
            )
            y += 40f
        }
        y += 18f

        // Bill section
        canvas.drawText("আনুমানিক বিদ্যুৎ বিল (ভ্যাট ও ডিমান্ড চার্জ ছাড়া)", MARGIN, y + 26f, sectionPaint)
        y += 40f
        canvas.drawLine(MARGIN, y, pageWidth - MARGIN, y, linePaint)
        y += 28f

        bill.slabCharges.forEach { sc ->
            val rateStr = AppStrings.formatRateRange(sc.slab.effectiveMinRate, sc.slab.effectiveMaxRate)
            val uncertainTag = if (sc.slab.uncertain && sc.slab.hasRange) " (অনিশ্চিত)" else ""
            canvas.drawText(
                "${sc.slab.labelBn}$uncertainTag: ${AppStrings.formatUnits(sc.units)} ইউনিট × $rateStr",
                MARGIN + 8f,
                y,
                bodyPaint
            )
            canvas.drawText(
                AppStrings.formatTkRange(sc.minCostTk, sc.maxCostTk),
                pageWidth - MARGIN - 240f,
                y,
                bodyBoldPaint
            )
            y += 40f
        }

        y += 8f
        val billBox = RectF(MARGIN, y, pageWidth - MARGIN, y + 84f)
        bgPaint.color = if (bill.hasUncertainty) amberBg else primaryLight
        canvas.drawRoundRect(billBox, 14f, 14f, bgPaint)
        val totalPaint = TextPaint(bodyBoldPaint).apply {
            color = if (bill.hasUncertainty) amberText else primaryColor
            textSize = 24f
        }
        canvas.drawText(
            "দৈনিক খরচ: ${AppStrings.formatTkRange(bill.minDailyTk, bill.maxDailyTk)}",
            MARGIN + 20f,
            y + 34f,
            totalPaint
        )
        canvas.drawText(
            "মাসিক খরচ (30 দিন): ${AppStrings.formatTkRange(bill.minMonthlyTk, bill.maxMonthlyTk)}",
            MARGIN + 20f,
            y + 68f,
            totalPaint
        )
        y += 104f

        if (bill.optionalMinTotalWithExtrasTk != null && bill.optionalMaxTotalWithExtrasTk != null) {
            val extras = buildList {
                bill.optionalVatPercent?.takeIf { it > 0 }?.let { add("VAT $it%") }
                bill.optionalDemandChargeTk?.takeIf { it > 0 }?.let { add("ডিমান্ড চার্জ ${AppStrings.formatTk(it)}") }
            }.joinToString(", ")
            canvas.drawText(
                "ঐচ্ছিক ($extras) সহ আনুমানিক মোট: ${
                    AppStrings.formatTkRange(
                        bill.optionalMinTotalWithExtrasTk!!,
                        bill.optionalMaxTotalWithExtrasTk!!
                    )
                }",
                MARGIN + 8f,
                y + 18f,
                mutedPaint
            )
            y += 46f
        }

        // Main wiring summary
        canvas.drawText(
            "মেইন লাইন: MCB ${main.mainMcbRatingA} A | কেবল ${main.mainCableSizeMm2} mm² | সার্কিট ${plan.circuits.size}টি",
            MARGIN + 8f,
            y + 20f,
            bodyBoldPaint
        )
        y += 54f

        // Safety & official notice footer
        val warnBox = RectF(MARGIN, pageHeight - 150f, pageWidth - MARGIN, pageHeight - 36f)
        bgPaint.color = redBg
        canvas.drawRoundRect(warnBox, 14f, 14f, bgPaint)
        val warnPaint = TextPaint(mutedPaint).apply {
            color = redText
            textSize = 18f
        }
        canvas.drawText(
            "এগুলো আনুমানিক মান। চূড়ান্ত কেবল ও ব্রেকার লাইসেন্সপ্রাপ্ত ইলেকট্রিশিয়ান দ্বারা যাচাই করুন।",
            MARGIN + 20f,
            pageHeight - 104f,
            warnPaint
        )
        canvas.drawText(
            AppStrings.OFFICIAL_APK_NOTICE_BN,
            MARGIN + 20f,
            pageHeight - 68f,
            warnPaint
        )
    }

    private fun drawKpi(
        canvas: Canvas,
        label: String,
        value: String,
        x: Float,
        y: Float,
        labelPaint: TextPaint,
        valuePaint: TextPaint
    ) {
        canvas.drawText(label, x, y, labelPaint)
        canvas.drawText(value, x, y + 38f, valuePaint)
    }
}
