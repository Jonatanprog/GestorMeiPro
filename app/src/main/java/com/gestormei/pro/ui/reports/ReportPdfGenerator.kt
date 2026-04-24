package com.gestormei.pro.ui.reports

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.gestormei.pro.data.model.Transaction
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportFileExporter {

    fun exportPdfPaged(
        context: Context,
        title: String,
        state: ReportsUiState
    ) = runCatching {
        val nf = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
        val dfHeader = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR"))
        val dfTx = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))

        val txs = state.filteredTransactions

        val pdf = PdfDocument()

        val pageWidth = 595
        val pageHeight = 842
        val left = 40f
        val right = 555f
        val top = 50f
        val bottom = 820f

        val paint = Paint().apply { isAntiAlias = true }

        fun newPage(pageNumber: Int): Pair<PdfDocument.Page, Canvas> {
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas
            return page to canvas
        }

        var pageNumber = 1
        var (page, canvas) = newPage(pageNumber)

        var y = top

        fun drawTitleAndSummary() {
            y = top

            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 18f
            canvas.drawText(title, left, y, paint)

            y += 22
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 11f
            canvas.drawText("Gerado em: ${dfHeader.format(Date())}", left, y, paint)

            y += 26
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 13f
            canvas.drawText("Resumo", left, y, paint)

            y += 18
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 12f
            canvas.drawText("Receita: ${nf.format(state.revenue)}", left, y, paint)
            y += 16
            canvas.drawText("Despesa: ${nf.format(state.expense)}", left, y, paint)
            y += 16
            canvas.drawText("Saldo: ${nf.format(state.profit)}", left, y, paint)

            y += 18
            paint.textSize = 11f
            canvas.drawText("Transações no período: ${txs.size}", left, y, paint)

            y += 22
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 13f
            canvas.drawText("Transações (todas)", left, y, paint)

            y += 16
            paint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            paint.textSize = 10f

            // header da “tabela”
            canvas.drawText("DATA        TIPO  VALOR        CATEGORIA        DESCRIÇÃO", left, y, paint)
            y += 12
            canvas.drawLine(left, y, right, y, Paint().apply { strokeWidth = 1f; color = android.graphics.Color.LTGRAY })
            y += 10
        }

        fun nextPage() {
            pdf.finishPage(page)
            pageNumber += 1
            val np = newPage(pageNumber)
            page = np.first
            canvas = np.second
            drawTitleAndSummary()
        }

        drawTitleAndSummary()

        fun txLine(t: Transaction): String {
            val date = dfTx.format(Date(t.date))
            val tipo = if (t.type == "REVENUE") "REC " else "DES "
            val valor = nf.format(t.value).padEnd(12)
            val cat = (t.category.ifBlank { "Sem cat." }).take(14).padEnd(14)
            val desc = t.description.take(40)
            return "$date  $tipo $valor  $cat  $desc"
        }

        txs.forEach { t ->
            if (y > bottom - 14) {
                nextPage()
            }
            canvas.drawText(txLine(t), left, y, paint)
            y += 12
        }

        pdf.finishPage(page)

        val outFile = File(context.cacheDir, "relatorio_${System.currentTimeMillis()}.pdf")
        FileOutputStream(outFile).use { pdf.writeTo(it) }
        pdf.close()

        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    }

    fun exportCsv(
        context: Context,
        title: String,
        state: ReportsUiState
    ) = runCatching {
        val df = SimpleDateFormat("yyyy-MM-dd", Locale("pt", "BR"))
        val txs = state.filteredTransactions

        val sb = StringBuilder()
        sb.appendLine("title,$title")
        sb.appendLine("date,type,value,category,description,clientId,transactionId")

        txs.forEach { t ->
            val date = df.format(Date(t.date))
            val type = t.type
            val value = t.value.toString()
            val category = t.category.replace(",", " ").replace("\n", " ").trim()
            val description = t.description.replace(",", " ").replace("\n", " ").trim()
            val clientId = t.clientId.replace(",", " ").trim()
            val id = t.id.replace(",", " ").trim()

            sb.appendLine("$date,$type,$value,$category,$description,$clientId,$id")
        }

        val outFile = File(context.cacheDir, "relatorio_${System.currentTimeMillis()}.csv")
        outFile.writeText(sb.toString(), Charsets.UTF_8)

        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    }
}