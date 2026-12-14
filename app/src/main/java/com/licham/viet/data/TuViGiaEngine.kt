package com.licham.viet.data

import java.time.LocalDate

/**
 * Tử Vi Gia - trả lời theo từ khóa (không cần mạng, không gọi API).
 * Kết hợp: chủ đề trong câu hỏi + chi tiết ngày + bản mệnh của người dùng.
 */
object TuViGiaEngine {

    const val NAME = "Tử Vi Gia"

    val quickQuestions = listOf(
        "Hôm nay làm gì tốt?",
        "Tình duyên của tôi thế nào?",
        "Công việc có thuận lợi không?",
        "Tài lộc hôm nay ra sao?",
        "Có nên đi xa hôm nay?",
        "Khai trương, động thổ hôm nay được không?",
        "Sức khỏe cần lưu ý gì?",
        "Màu và số may mắn?"
    )

    private enum class Topic(val keywords: List<String>) {
        GREETING(listOf(" chao ", "xin chao", " hello ", " alo ", "cam on", " hi ")),
        BIG_EVENT(
            listOf(
                "khai truong", "dong tho", "nhap trach", "tan gia", "cat noc", "mua nha", "mua dat",
                "mua xe", "dam cuoi", "le cuoi", "cuoi hoi", "an hoi", "dam hoi", "to chuc cuoi",
                "ky hop dong", "chon ngay", "ngay tot", "ngay xau"
            )
        ),
        LOVE(
            listOf(
                "tinh duyen", "tinh yeu", "nguoi yeu", "ban trai", "ban gai", "hen ho", "ket hon",
                "hon nhan", "chia tay", "tinh cam", "doc than", " yeu ", " chong ", " vo "
            )
        ),
        WORK(
            listOf(
                "cong viec", "viec lam", "xin viec", "phong van", "thang chuc", "tang luong",
                "nghi viec", "doi viec", "dong nghiep", " sep ", "kinh doanh", "khoi nghiep",
                "du an", "hop dong", "cong ty", "su nghiep"
            )
        ),
        MONEY(
            listOf(
                "tai loc", "tai van", "dau tu", "chung khoan", "co phieu", " tien ", "xo so",
                "lam giau", " vay ", "mua ban", "loi nhuan", "thu nhap", "tien bac", "lam an"
            )
        ),
        HEALTH(
            listOf(
                "suc khoe", " benh ", "om dau", "mat ngu", "phau thuat", "kham benh", " thuoc ",
                "met moi", "stress", "tinh than"
            )
        ),
        STUDY(
            listOf(
                "hoc tap", "di hoc", "thi cu", "ky thi", "di thi", "bai thi", "ket qua thi",
                "du hoc", "tot nghiep", "dai hoc", "luan van", "diem so"
            )
        ),
        TRAVEL(
            listOf(
                "di xa", "du lich", "xuat hanh", "chuyen di", "di choi", "may bay", "cong tac",
                "ve que", "nuoc ngoai"
            )
        ),
        FAMILY(
            listOf(
                "gia dao", "gia dinh", "cha me", "con cai", "anh em", "hang xom", "ban tho",
                "huong nha", "huong bep", "phong thuy", "nha cua", "bo me", "ong ba"
            )
        ),
        LUCKY(listOf("may man", "mau hop", "so may", "con so", "mau sac", "mau gi")),
        PROFILE(
            listOf(
                "tuoi toi", " menh ", "ban menh", "cung phi", "la so", "tu vi", "tinh cach",
                "van menh", "nam sinh", "con giap"
            )
        ),
        TODAY(
            listOf(
                "hom nay", "ngay nay", "hien tai", "gio tot", "gio hoang dao", "nen lam gi",
                "nen tranh", "lam gi"
            )
        )
    }

    private val closings = listOf(
        "Tử vi chỉ là kim chỉ nam tham khảo, phúc đức và nỗ lực của chính bạn mới là gốc rễ.",
        "Mệnh có thể cho thời, nhưng việc nên làm vẫn nằm ở tay bạn. Chúc bạn an nhiên.",
        "Thuận thời thì tiến, nghịch thời thì chậm lại một nhịp, không có gì phải vội.",
        "Có đức mặc sức mà ăn. Giữ tâm lành, mọi việc sẽ dần hanh thông."
    )

    private val yearRegex = Regex("\\b(19[3-9][0-9]|20[0-2][0-9]|2030)\\b")

    private fun detectTopic(folded: String): Topic? {
        var best: Topic? = null
        var bestScore = 0
        for (topic in Topic.values()) {
            val score = topic.keywords.count { folded.contains(it) }
            if (score > bestScore) {
                best = topic
                bestScore = score
            }
        }
        return best
    }

    private fun tone(score: Int): String = when {
        score >= 75 -> "rất thuận lợi"
        score >= 60 -> "khá thuận lợi"
        score >= 45 -> "bình thường, nên cân nhắc kỹ"
        else -> "chưa thuận, nên thận trọng"
    }

    /** Lời khuyên cố định trong ngày, hiển thị đầu thẻ. */
    fun dailyAdvice(date: LocalDate, name: String, birthYear: Int, isMale: Boolean): String {
        val d = LunarCalendarEngine.getDayDetails(date)
        val bt = LunarCalendarEngine.calculateBatTrach(birthYear, isMale)
        val who = name.ifBlank { "bạn" }
        val gio = d.gioHoangDao.take(3).joinToString(", ") { "${it.name} (${it.range})" }
        return buildString {
            append("Chào $who, tuổi ${bt.lunarYearCanChi} (mệnh ${bt.napAm}). ")
            append("Hôm nay ${d.weekdayName}, ngày ${d.dayCanChi}: ${d.scoreLabel.lowercase()} (${d.score}/100), ${tone(d.score)}.\n")
            append("• Nên: ${d.shouldDo.take(2).joinToString("; ")}\n")
            append("• Tránh: ${d.shouldAvoid.take(2).joinToString("; ")}\n")
            append("• Giờ hoàng đạo: $gio")
        }
    }

    /** Trả lời câu hỏi của người dùng. */
    fun answer(
        question: String,
        date: LocalDate,
        name: String,
        birthYear: Int,
        isMale: Boolean
    ): String {
        val d = LunarCalendarEngine.getDayDetails(date)
        val bt = LunarCalendarEngine.calculateBatTrach(birthYear, isMale)
        val yearCC = LunarCalendarEngine.getYearCanChi(birthYear)
        val who = name.ifBlank { "bạn" }
        val folded = " " + foldVietnamese(question) + " "
        val topic = detectTopic(folded)

        val gio = d.gioHoangDao.take(3).joinToString(", ") { "${it.name} (${it.range})" }
        val goodDirs = bt.directions.filter { it.isGood }
            .take(2).joinToString(", ") { "${it.direction} (${it.starName})" }
        val chi = yearCC.substringAfterLast(' ')
        val xungTuoi = d.tuoiXung.any { it.toString().contains(chi) }
        val toneText = tone(d.score)
        val ok = d.score >= 60

        val body = StringBuilder()

        when (topic) {
            Topic.GREETING -> {
                body.append("Chào $who! Tôi là $NAME. Bạn cứ hỏi về tình duyên, công việc, tài lộc, sức khỏe, đi xa, ")
                body.append("việc lớn (khai trương, động thổ, nhập trạch...) hoặc màu số may mắn nhé.")
            }

            Topic.BIG_EVENT -> {
                body.append("Về việc lớn: hôm nay ${d.dayCanChi} đạt ${d.score}/100, $toneText.\n")
                if (xungTuoi) body.append("Ngày này có xung với tuổi $yearCC của bạn, nên cân nhắc dời sang ngày khác.\n")
                if (ok && !xungTuoi) {
                    body.append("Có thể tiến hành nếu đã chuẩn bị đủ. Nên chọn một trong các giờ ${gio}.\n")
                } else if (!xungTuoi) {
                    body.append("Với việc quan trọng như khai trương, cưới hỏi, động thổ, nhập trạch, bạn nên chọn ngày từ 70 điểm trở lên.\n")
                }
                body.append("Bạn có thể dùng mục Xem Ngày Tốt trong ứng dụng để tìm ngày hợp tuổi $yearCC.\n")
                body.append("Điều cần tránh hôm nay: ${d.shouldAvoid.take(2).joinToString("; ")}.")
            }

            Topic.LOVE -> {
                body.append("Về tình duyên: ngày ${d.dayCanChi} $toneText.\n")
                body.append(
                    if (ok) "Thích hợp để mở lời, hẹn hò, gặp gỡ gia đình hai bên; nên chọn giờ ${gio}.\n"
                    else "Nên giữ lời nói nhẹ nhàng, tránh tranh cãi và quyết định vội vàng. Nếu có hẹn quan trọng, chọn giờ ${gio}.\n"
                )
                body.append("Mệnh ${bt.napAm} thường hợp với người biết lắng nghe và ổn định; hãy chân thành thay vì thử lòng nhau.\n")
                body.append("Mẹo: gửi năm sinh của người ấy (ví dụ 1994) để xem độ hợp tuổi.")
            }

            Topic.WORK -> {
                body.append("Về công việc: hôm nay $toneText (${d.score}/100).\n")
                body.append(
                    if (ok) "Phù hợp để đề xuất ý tưởng, phỏng vấn, ký kết, trình bày với cấp trên. Giờ tốt: ${gio}.\n"
                    else "Nên hoàn thiện việc đang dở, chuẩn bị kỹ và hoãn các quyết định lớn sang ngày điểm cao hơn.\n"
                )
                body.append("Nên: ${d.shouldDo.take(2).joinToString("; ")}.\n")
                body.append("Lưu ý: ${d.shouldAvoid.take(2).joinToString("; ")}.")
            }

            Topic.MONEY -> {
                body.append("Về tài lộc: ngày ${d.dayCanChi}, $toneText.\n")
                body.append(
                    if (ok) "Có thể xem xét giao dịch, ký hợp đồng, thu hồi công nợ; vẫn nên tính toán kỹ và chỉ dùng phần tiền nhàn rỗi.\n"
                    else "Hạn chế đầu tư mạo hiểm, cho vay hoặc vay nợ lớn. Ưu tiên giữ vốn và kiểm tra lại chi tiêu.\n"
                )
                body.append("Màu hợp: ${d.luckyColors.joinToString(", ")}. Số may mắn: ${d.luckyNumbers.joinToString(", ")}.\n")
                body.append("Đây là gợi ý tham khảo, không phải lời khuyên đầu tư tài chính.")
            }

            Topic.HEALTH -> {
                body.append("Về sức khỏe: hôm nay $toneText.\n")
                body.append("Nên giữ nhịp sinh hoạt đều, ngủ đủ giấc, uống đủ nước và vận động nhẹ. ")
                body.append(if (ok) "Tinh thần khá ổn, tốt cho việc đi khám định kỳ.\n" else "Tránh thức khuya, nóng giận và việc quá sức.\n")
                body.append("Tử vi không thay thế bác sĩ. Nếu có triệu chứng bất thường kéo dài, hãy đi khám sớm.")
            }

            Topic.STUDY -> {
                body.append("Về học tập, thi cử: hôm nay $toneText (${d.score}/100).\n")
                body.append(
                    if (ok) "Đầu óc minh mẫn, phù hợp học bài mới, làm bài kiểm tra, nộp hồ sơ. Giờ tốt: ${gio}.\n"
                    else "Nên ôn lại kiến thức đã học thay vì học dồn, nghỉ ngơi hợp lý để giữ sức.\n"
                )
                body.append("Mẹo: học theo khung giờ hoàng đạo và đặt bàn học quay về hướng tốt: ${goodDirs}.")
            }

            Topic.TRAVEL -> {
                body.append("Về xuất hành, đi xa: ngày ${d.dayCanChi} $toneText.\n")
                if (xungTuoi) body.append("Ngày này xung tuổi $yearCC của bạn, nên cẩn thận hơn khi di chuyển.\n")
                body.append("Giờ xuất hành tốt: ${gio}.\n")
                body.append("Hướng hợp với bạn (theo Bát Trạch): ${goodDirs}.\n")
                body.append("Dù ngày tốt hay xấu, hãy kiểm tra xe, giữ an toàn và tuân thủ luật giao thông.")
            }

            Topic.FAMILY -> {
                body.append("Về gia đạo, nhà cửa: bản mệnh $yearCC thuộc cung phi ${bt.cungPhi}.\n")
                body.append("Hướng tốt nên chọn cho bàn thờ, bàn làm việc, giường ngủ: ${goodDirs}.\n")
                body.append("Hôm nay ngày $toneText nên ")
                body.append(if (ok) "tiện cho việc dọn dẹp, sắp xếp bàn thờ, họp mặt gia đình." else "ưu tiên nói chuyện nhẹ nhàng, tránh va chạm với người thân.")
            }

            Topic.LUCKY -> {
                body.append("Hôm nay ngày ${d.dayCanChi} có:\n")
                body.append("• Màu hợp: ${d.luckyColors.joinToString(", ")}\n")
                body.append("• Số may mắn: ${d.luckyNumbers.joinToString(", ")}\n")
                body.append("• Giờ hoàng đạo: ${gio}\n")
                body.append("Mệnh ${bt.napAm} của bạn nên ưu tiên hướng ${goodDirs}.")
            }

            Topic.PROFILE -> {
                body.append("Bản mệnh của $who:\n")
                body.append("• Năm sinh âm lịch: ${bt.lunarYearCanChi}\n")
                body.append("• Nạp âm: ${bt.napAm}\n")
                body.append("• Cung phi Bát Trạch: ${bt.cungPhi}\n")
                body.append("• Hướng cát lợi: ${goodDirs}\n")
                body.append("Hôm nay ngày ${d.dayCanChi}: ${tone(d.score)}.")
            }

            Topic.TODAY, null -> {
                body.append("Hôm nay ${d.weekdayName}, ngày ${d.dayCanChi} (${d.scoreLabel.lowercase()}, ${d.score}/100), $toneText.\n")
                body.append("• Nên: ${d.shouldDo.take(3).joinToString("; ")}\n")
                body.append("• Tránh: ${d.shouldAvoid.take(3).joinToString("; ")}\n")
                body.append("• Giờ hoàng đạo: ${gio}")
                if (xungTuoi) body.append("\n• Ngày xung với tuổi $yearCC của bạn, hãy thận trọng.")
                if (topic == null) {
                    body.append("\n\nBạn có thể hỏi cụ thể hơn về: tình duyên, công việc, tài lộc, sức khỏe, đi xa, học tập, gia đạo hoặc việc lớn như khai trương, động thổ.")
                }
            }
        }

        // Nếu câu hỏi có năm sinh người khác: xem hợp tuổi
        val partnerYear = yearRegex.find(folded)?.value?.toIntOrNull()
        if (partnerYear != null && partnerYear != birthYear && topic != Topic.GREETING) {
            val (score, desc) = LunarCalendarEngine.checkCompatibility(birthYear, partnerYear)
            body.append("\n\nTuổi $partnerYear với bạn ($yearCC): độ hòa hợp $score%. $desc")
        }

        body.append("\n\n").append(closings[(date.dayOfYear + question.length) % closings.size])
        return body.toString()
    }
}
