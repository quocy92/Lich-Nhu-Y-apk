package com.licham.viet.data

import java.text.Normalizer

/** Bỏ dấu tiếng Việt + chữ thường, dùng cho tìm kiếm / so khớp từ khóa. */
fun foldVietnamese(input: String): String {
    val decomposed = Normalizer.normalize(input.lowercase(), Normalizer.Form.NFD)
    return decomposed.replace(Regex("\\p{Mn}+"), "").replace('đ', 'd')
}

/**
 * Một bài văn khấn.
 * Trong [content] có các ô tự điền: {TEN} (tên người dùng), {NGAY} {THANG} (ngày, tháng âm lịch hôm nay),
 * {NAM} (can chi năm). Phần ……… là chỗ gia chủ tự điền.
 */
data class VanKhan(
    val id: String,
    val category: String,
    val title: String,
    val occasion: String,
    val offerings: String,
    val content: String,
    val note: String
)

object VanKhanData {

    const val ALL = "Tất cả"

    val categories = listOf(
        "Hằng ngày & tháng",
        "Gia tiên & Giỗ",
        "Lễ Tết",
        "Kinh doanh",
        "Nhà cửa & Xe",
        "Cưới hỏi & Sinh nở",
        "Chùa, Đền & Sao hạn"
    )

    fun render(content: String, name: String, lunarDay: Int, lunarMonth: Int, yearCanChi: String): String =
        content
            .replace("{TEN}", name.ifBlank { "………………" })
            .replace("{NGAY}", lunarDay.toString())
            .replace("{THANG}", lunarMonth.toString())
            .replace("{NAM}", yearCanChi)

    fun matches(vk: VanKhan, query: String): Boolean {
        if (query.isBlank()) return true
        val q = foldVietnamese(query.trim())
        return foldVietnamese(vk.title).contains(q) || foldVietnamese(vk.occasion).contains(q)
    }

    // ---- Các đoạn dùng chung ----
    private const val PHAT = "Nam mô A Di Đà Phật! Nam mô A Di Đà Phật! Nam mô A Di Đà Phật!"

    private const val CHIN_PHUONG =
        "Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.\n" +
            "Con kính lạy Hoàng Thiên Hậu Thổ, chư vị Tôn Thần."

    private const val THAN_LINH =
        "Con kính lạy ngài Đương niên Hành khiển, ngài Bản cảnh Thành hoàng, ngài Bản xứ Thổ địa, " +
            "ngài Bản gia Táo quân cùng chư vị Thần linh cai quản trong khu vực này."

    private const val TIEN_TO =
        "Con kính lạy Tổ tiên, ông bà, cha mẹ và các vị hương linh nội ngoại họ ………………"

    private const val TIN_CHU =
        "Tín chủ (chúng) con là: {TEN}\nNgụ tại: ………………………………………\n" +
            "Hôm nay là ngày {NGAY} tháng {THANG} năm {NAM} (âm lịch)."

    private const val KET =
        "Chúng con lễ bạc tâm thành, kính mời các ngài giáng lâm án tọa, chứng giám lòng thành, " +
            "thụ hưởng lễ vật. Cúi xin phù hộ độ trì cho gia đình chúng con bình an, mạnh khỏe, " +
            "công việc hanh thông, vạn sự như ý.\nChúng con kính cẩn dâng lễ, cúi xin được phù hộ. Cẩn cáo!"

    private fun p(vararg parts: String): String = parts.joinToString("\n\n")

    val all: List<VanKhan> = listOf(

        // ===================== HẰNG NGÀY & THÁNG =====================
        VanKhan(
            id = "mung1_ram",
            category = "Hằng ngày & tháng",
            title = "Văn khấn Mùng 1 và Rằm hằng tháng",
            occasion = "Ngày mùng 1 và ngày 15 âm lịch mỗi tháng, tại bàn thờ gia tiên",
            offerings = "Hương, hoa tươi, đèn nến, đĩa trái cây, nước sạch hoặc trà, rượu; có thể thêm xôi, chè, bánh kẹo hoặc mâm cơm chay mặn.",
            content = p(
                PHAT, CHIN_PHUONG, THAN_LINH, TIEN_TO, TIN_CHU,
                "Nhân ngày (mùng 1 / rằm) tháng {THANG}, tín chủ con thành tâm sắm sửa hương hoa, trà quả, " +
                    "đèn nến, lễ vật dâng lên trước án.\n" +
                    "Kính mời các cụ Tổ tiên, ông bà, cha mẹ cùng các vị hương linh nội ngoại cùng về chứng giám, " +
                    "thụ hưởng lễ vật.\n" +
                    "Cúi xin chư vị phù hộ độ trì cho con cháu mạnh khỏe, bình an, học hành tấn tới, làm ăn thuận lợi, " +
                    "gia đạo hưng thịnh.",
                KET
            ),
            note = "Nên cúng vào buổi sáng, trước 12 giờ trưa. Khấn xong đợi hết một tuần hương thì hạ lễ, " +
                "dùng lộc cùng cả nhà. Thay chữ (mùng 1 / rằm) cho đúng ngày cúng."
        ),
        VanKhan(
            id = "than_tai_hang_ngay",
            category = "Hằng ngày & tháng",
            title = "Văn khấn Thần Tài, Thổ Địa hằng ngày",
            occasion = "Thắp hương hằng ngày, mùng 1 và rằm, tại bàn thờ Ông Địa - Thần Tài",
            offerings = "Hương, nước sạch, rượu, trà, bánh kẹo, trái cây, hoa tươi; ngày rằm, mùng 1 thêm gà luộc hoặc heo quay nếu có điều kiện.",
            content = p(
                PHAT,
                "Con kính lạy ngài Kim niên Đương cai Thái tuế chí đức Tôn thần.\n" +
                    "Con kính lạy ngài Bản xứ Thổ địa, ngài Thần Tài cai quản nơi đây.",
                TIN_CHU,
                "Tín chủ con thành tâm kính dâng hương hoa, lễ vật, cúi xin các ngài chứng giám.\n" +
                    "Xin các ngài phù hộ cho gia đình (cửa hàng) con làm ăn thuận lợi, buôn may bán đắt, " +
                    "tiền tài vượng tiến, lộc đến đầy nhà, người người khỏe mạnh, mọi sự hanh thông.",
                "Chúng con xin kính cẩn tâu trình. Cẩn cáo!"
            ),
            note = "Nếu chỉ thắp hương hằng ngày có thể khấn rút gọn: nêu họ tên, địa chỉ và xin các ngài phù hộ. " +
                "Dọn dẹp bàn thờ sạch sẽ, thay nước mỗi ngày."
        ),
        VanKhan(
            id = "gia_tien_hang_ngay",
            category = "Hằng ngày & tháng",
            title = "Văn khấn Gia tiên hằng ngày (thắp hương)",
            occasion = "Thắp hương sáng hoặc tối tại bàn thờ gia tiên",
            offerings = "Một nén hương hoặc ba nén hương, nước sạch, hoa quả (nếu có).",
            content = p(
                PHAT,
                "Con kính lạy Tổ tiên, ông bà, cha mẹ và các vị hương linh nội ngoại họ ………………\n" +
                    "Hôm nay là ngày {NGAY} tháng {THANG} năm {NAM} (âm lịch), con là {TEN}, " +
                    "thắp nén hương thơm, thành tâm kính mời gia tiên về chứng giám.\n" +
                    "Cúi xin phù hộ cho con cháu trong nhà mạnh khỏe, bình an, học hành tấn tới, công việc thuận lợi.\n" +
                    "Con xin kính lễ."
            ),
            note = "Thắp hương rồi khấn thầm hoặc khấn nhỏ, sau đó vái ba vái. Không cần mâm cúng lớn."
        ),

        // ===================== GIA TIÊN & GIỖ =====================
        VanKhan(
            id = "gio",
            category = "Gia tiên & Giỗ",
            title = "Văn khấn Giỗ (giỗ ông bà, cha mẹ)",
            occasion = "Ngày húy kỵ (ngày mất âm lịch) của người thân, tại nhà hoặc từ đường",
            offerings = "Mâm cơm mặn (gà, xôi, canh, các món người mất ưa thích), hương, hoa, đèn nến, trầu cau, rượu, nước, trái cây, vàng mã.",
            content = p(
                PHAT, CHIN_PHUONG, THAN_LINH,
                TIN_CHU,
                "Nhân ngày húy kỵ (giỗ) của (ông / bà / cha / mẹ) ………………, hiệu ………………, " +
                    "mất ngày … tháng … năm …, tín chủ con cùng toàn thể con cháu thành tâm sắm lễ, " +
                    "hương hoa, trà quả, mâm cỗ dâng lên trước án.\n" +
                    "Kính mời hương linh (ông / bà / cha / mẹ) cùng các vị tiên linh họ ……………… " +
                    "về nhà chứng giám lòng thành, thụ hưởng lễ vật.\n" +
                    "Nhớ ơn sinh thành nuôi dưỡng, con cháu nguyện sống hiếu thuận, giữ gìn nếp nhà, " +
                    "cúi xin phù hộ cho con cháu mạnh khỏe, bình an, làm ăn tấn tới.",
                KET
            ),
            note = "Nên làm lễ vào buổi sáng hoặc đúng ngày giỗ, một số nhà cúng từ chiều hôm trước (tiên thường). " +
                "Điền đúng tên, hiệu và ngày mất của người được giỗ."
        ),
        VanKhan(
            id = "tao_mo",
            category = "Gia tiên & Giỗ",
            title = "Văn khấn Tảo mộ (Tết Thanh Minh, cuối năm)",
            occasion = "Tiết Thanh Minh (đầu tháng 3 âm lịch) hoặc dịp cuối năm khi thăm mộ phần",
            offerings = "Hương, hoa, nước, rượu, trái cây, bánh kẹo, xôi gà; dụng cụ dọn dẹp mộ.",
            content = p(
                PHAT,
                "Con kính lạy ngài Thần linh Thổ địa cai quản khu vực nghĩa trang này.\n" +
                    "Con kính lạy hương linh (ông / bà / cha / mẹ) ………………",
                TIN_CHU,
                "Nhân tiết Thanh Minh, con cháu đến thăm mộ phần, dọn dẹp cỏ rác, sửa sang phần mộ, " +
                    "thành tâm dâng hương hoa, lễ vật.\n" +
                    "Kính xin ngài Thổ địa cho phép con cháu được dọn dẹp, tu sửa phần mộ. " +
                    "Kính mời hương linh về thụ hưởng, phù hộ cho con cháu bình an, hạnh phúc, " +
                    "gia đạo yên vui.",
                "Con xin kính lễ. Cẩn cáo!"
            ),
            note = "Khấn Thổ địa trước rồi mới khấn người thân. Dọn dẹp xong mới bày lễ, mang rác đi hết."
        ),

        // ===================== LỄ TẾT =====================
        VanKhan(
            id = "ong_cong_ong_tao",
            category = "Lễ Tết",
            title = "Văn khấn Ông Công, Ông Táo (23 tháng Chạp)",
            occasion = "Ngày 23 tháng Chạp, tiễn Táo quân về trời",
            offerings = "Ba bộ mũ áo Táo quân (hoặc hai mũ nam, một mũ nữ), cá chép sống thả ao, hương, hoa, trầu cau, rượu, nước, trái cây, bánh kẹo, mâm cơm cúng.",
            content = p(
                PHAT, CHIN_PHUONG,
                "Con kính lạy Đức Ông Thổ Công, ngài Đông Trù Tư Mệnh Táo phủ Thần quân, " +
                    "chư vị Thần linh cai quản gia đình.",
                TIN_CHU,
                "Nhân ngày 23 tháng Chạp, tín chủ con sắm sửa hương hoa, lễ vật, mũ áo, cá chép, " +
                    "thành tâm kính tiễn ông bà Táo về chầu Trời, tâu trình việc dương gian trong năm qua.\n" +
                    "Cúi xin các ngài chứng giám lòng thành, lên chầu Thiên đình nói những điều tốt đẹp, " +
                    "xin cho gia đình con năm mới bình an, tài lộc đầy nhà, vạn sự hanh thông.\n" +
                    "Cuối năm xin các ngài sớm trở về cai quản, bảo hộ gia đạo.",
                "Chúng con xin kính cẩn tâu trình. Cẩn cáo!"
            ),
            note = "Sau khi khấn, hóa vàng mã và mũ áo, mang cá chép thả ra ao hồ, sông sạch."
        ),
        VanKhan(
            id = "tat_nien",
            category = "Lễ Tết",
            title = "Văn khấn Tất niên (cúng cuối năm)",
            occasion = "Chiều ngày 29 hoặc 30 tháng Chạp, cúng gia tiên và thần linh cuối năm",
            offerings = "Mâm cỗ Tất niên (gà, giò, nem, canh măng, bánh chưng), hương, hoa, đèn nến, trầu cau, rượu, nước, trái cây, vàng mã.",
            content = p(
                PHAT, CHIN_PHUONG, THAN_LINH, TIEN_TO,
                TIN_CHU,
                "Năm cũ sắp qua, xuân mới sắp đến. Nhân ngày cuối năm, tín chủ con sắm sửa hương hoa, " +
                    "lễ vật, bánh chưng, mâm cỗ, dâng lên trước án làm lễ Tất niên.\n" +
                    "Cảm tạ các ngài, Tổ tiên đã che chở, phù hộ cho gia đình con suốt một năm qua.\n" +
                    "Kính mời các cụ về ăn Tết cùng con cháu, thụ hưởng lễ vật. Cúi xin phù hộ cho con cháu " +
                    "năm mới mạnh khỏe, bình an, làm ăn phát đạt, gia đạo yên vui.",
                KET
            ),
            note = "Nên dọn dẹp bàn thờ, thay bát hương nếu cần trước khi cúng. Lễ Tất niên cúng gia tiên, " +
                "sau đó cả nhà sum họp ăn cơm."
        ),
        VanKhan(
            id = "giao_thua_ngoai_troi",
            category = "Lễ Tết",
            title = "Văn khấn Giao thừa (ngoài trời)",
            occasion = "Đêm 30 tháng Chạp (hoặc 29 nếu tháng thiếu), cúng ngoài sân hoặc trước cửa nhà",
            offerings = "Hương, hoa, đèn nến, trầu cau, rượu, nước, trái cây, bánh chưng hoặc bánh tét, gà luộc, xôi, giò chả, vàng mã.",
            content = p(
                PHAT,
                "Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.\n" +
                    "Con kính lạy Hoàng Thiên Hậu Thổ, chư vị Tôn Thần.\n" +
                    "Con kính lạy ngài Tân niên Đương niên Hành khiển, ngài Cựu niên Đương niên Hành khiển, " +
                    "chư vị Hành binh Phán quan, ngài Bản cảnh Thành hoàng, ngài Bản xứ Thổ địa.",
                TIN_CHU,
                "Nay phút Giao thừa, năm cũ đã qua, năm mới đã đến, ngài Tân niên Hành khiển nhận bàn giao " +
                    "công việc của ngài Cựu niên Hành khiển.\n" +
                    "Tín chủ con thành tâm sắm sửa hương hoa, lễ vật dâng lên trước án, kính mời chư vị " +
                    "chứng giám lòng thành.\n" +
                    "Cúi xin các ngài phù hộ độ trì cho gia đình chúng con trong năm mới được bình an, " +
                    "mạnh khỏe, làm ăn tấn tới, vạn sự hanh thông.",
                KET
            ),
            note = "Khấn đúng thời khắc Giao thừa. Sau khi hương cháy hết thì hóa vàng. Nhiều gia đình cúng " +
                "ngoài trời trước, sau đó vào nhà cúng gia tiên."
        ),
        VanKhan(
            id = "giao_thua_trong_nha",
            category = "Lễ Tết",
            title = "Văn khấn Giao thừa (trong nhà)",
            occasion = "Đêm Giao thừa, cúng tại bàn thờ gia tiên",
            offerings = "Mâm cỗ Giao thừa, hương, hoa, đèn nến, trầu cau, rượu, nước, trái cây.",
            content = p(
                PHAT, CHIN_PHUONG, THAN_LINH, TIEN_TO,
                TIN_CHU,
                "Hôm nay là phút Giao thừa, năm cũ qua đi, năm mới đến. Tín chủ con sắm sửa lễ vật, " +
                    "thắp nén hương thơm, kính mời Tổ tiên, ông bà, cha mẹ cùng về đón xuân, ăn Tết với con cháu.\n" +
                    "Cúi xin gia tiên phù hộ cho con cháu năm mới mạnh khỏe, bình an, " +
                    "gia đình hòa thuận, công việc hanh thông, phúc lộc đầy nhà.",
                KET
            ),
            note = "Sau lễ Giao thừa, cả nhà chúc Tết nhau và có thể đi lễ chùa, hái lộc đầu năm."
        ),
        VanKhan(
            id = "mung1_tet",
            category = "Lễ Tết",
            title = "Văn khấn Mùng 1 Tết (Tân niên)",
            occasion = "Sáng mùng 1 Tết Nguyên Đán, tại bàn thờ gia tiên",
            offerings = "Mâm cỗ mặn hoặc chay, bánh chưng, giò chả, hương, hoa, đèn nến, trầu cau, rượu, nước, trái cây, mứt Tết.",
            content = p(
                PHAT, CHIN_PHUONG, THAN_LINH, TIEN_TO,
                "Tín chủ (chúng) con là: {TEN}\nNgụ tại: ………………………………………\n" +
                    "Hôm nay là ngày mùng Một Tết Nguyên Đán.",
                "Nhân ngày đầu năm mới, tín chủ con sắm sửa hương hoa, lễ vật dâng lên trước án.\n" +
                    "Kính mời Tổ tiên, ông bà, cha mẹ cùng các vị tiên linh về hưởng Tết cùng con cháu.\n" +
                    "Cúi xin phù hộ cho gia đình con năm mới Tấn tài, Tấn lộc, Tấn phúc, Tấn khang; " +
                    "mọi người mạnh khỏe, công danh thuận lợi, con cháu hiếu thảo, học hành giỏi giang.",
                KET
            ),
            note = "Mùng 1 nên nói lời hay ý đẹp, tránh quét nhà, cãi vã, vay mượn. Có thể cúng thêm mùng 2, mùng 3."
        ),
        VanKhan(
            id = "hoa_vang",
            category = "Lễ Tết",
            title = "Văn khấn Hóa vàng, tiễn gia tiên",
            occasion = "Mùng 3 hoặc mùng 4 Tết, hóa vàng tiễn ông bà trở về cõi thiêng",
            offerings = "Hương, hoa, rượu, nước, bánh kẹo, trái cây, vàng mã.",
            content = p(
                PHAT,
                "Con kính lạy Tổ tiên, ông bà, cha mẹ và các vị hương linh nội ngoại họ ………………\n" +
                    "Con kính lạy ngài Bản gia Thổ công, Táo quân.",
                TIN_CHU,
                "Tết đã hết, xuân đã tàn. Tín chủ con sắm sửa lễ vật, hương hoa, kính tiễn Tổ tiên, " +
                    "ông bà trở về nơi cõi thiêng.\n" +
                    "Chúng con kính dâng vàng mã, tiền bạc, xin các cụ nhận đủ, phù hộ cho con cháu " +
                    "quanh năm bình an, làm ăn tấn tới.\n" +
                    "Khi giỗ, Tết, rằm, mùng một, con cháu lại thành tâm kính mời các cụ về chứng giám.",
                "Con xin kính lễ. Cẩn cáo!"
            ),
            note = "Mỗi vùng miền hóa vàng vào ngày khác nhau (mùng 3, mùng 4 hoặc mùng 7). Làm ở nơi an toàn, tránh cháy nổ."
        ),
        VanKhan(
            id = "ram_thang_7",
            category = "Lễ Tết",
            title = "Văn khấn Rằm tháng Bảy (cúng chúng sinh)",
            occasion = "Ngày rằm tháng Bảy (Vu Lan, xá tội vong nhân), cúng ngoài sân hoặc trước cửa nhà",
            offerings = "Cháo loãng, gạo muối, bỏng ngô, khoai, bánh kẹo, nước, hoa quả, tiền vàng mã, hương, nến.",
            content = p(
                PHAT,
                "Con kính lạy Đức Địa Tạng Vương Bồ Tát.\n" +
                    "Con kính lạy chư vị Thần linh Thổ địa cai quản khu vực này.",
                TIN_CHU,
                "Nhân ngày rằm tháng Bảy, ngày xá tội vong nhân, tín chủ con thành tâm sắm sửa hương hoa, " +
                    "cháo loãng, gạo muối, bánh kẹo, tiền vàng, dâng lên trước án.\n" +
                    "Kính mời các vị cô hồn, các vị hương linh không nơi nương tựa, không người cúng bái, " +
                    "xin cùng về hưởng thụ lễ vật, nghe kinh, siêu thoát.\n" +
                    "Nguyện cho chư vị sớm được siêu sinh tịnh độ, không quấy nhiễu người dương, " +
                    "phù hộ cho gia đình con bình an, làm ăn thuận lợi.",
                "Nam mô A Di Đà Phật! Nam mô A Di Đà Phật! Nam mô A Di Đà Phật!"
            ),
            note = "Lễ cúng gia tiên rằm tháng Bảy riêng với lễ cúng chúng sinh. Cúng chúng sinh nên làm vào buổi chiều, " +
                "bày bên ngoài, không đặt trên bàn thờ gia tiên."
        ),

        // ===================== KINH DOANH =====================
        VanKhan(
            id = "than_tai_10_gieng",
            category = "Kinh doanh",
            title = "Văn khấn Vía Thần Tài (mùng 10 tháng Giêng)",
            occasion = "Ngày mùng 10 tháng Giêng, ngày vía Thần Tài, mở hàng đầu năm",
            offerings = "Heo quay hoặc gà luộc, tôm cua, trứng vịt luộc, cá lóc nướng, trái cây, bánh kẹo, rượu, nước, hoa, hương, vàng thỏi giấy.",
            content = p(
                PHAT,
                "Con kính lạy ngài Kim niên Đương cai Thái tuế chí đức Tôn thần.\n" +
                    "Con kính lạy ngài Thần Tài, ngài Thổ Địa, ngài Bản xứ Thổ công cai quản nơi đây.",
                TIN_CHU,
                "Nhân ngày vía Thần Tài, tín chủ con thành tâm sắm lễ vật, hương hoa, dâng lên trước án.\n" +
                    "Kính xin các ngài chứng giám, phù hộ cho cửa hàng (công ty) con trong năm mới " +
                    "mua may bán đắt, tiền vào như nước, buôn bán thuận lợi, khách hàng đông đúc, " +
                    "tránh điều thị phi, tiểu nhân, kiện tụng.\n" +
                    "Gia đình con mạnh khỏe, bình an, lộc tài đầy nhà.",
                "Chúng con xin kính cẩn tâu trình. Cẩn cáo!"
            ),
            note = "Nhiều người mua vàng mua may vào ngày này. Bày lễ sáng sớm, hóa vàng sau khi hương cháy hết."
        ),
        VanKhan(
            id = "khai_truong",
            category = "Kinh doanh",
            title = "Văn khấn Khai trương cửa hàng, công ty",
            occasion = "Ngày lành tháng tốt chọn để khai trương, mở cửa hàng, văn phòng, công ty",
            offerings = "Hương, hoa tươi, trái cây, rượu, nước, trà, bánh kẹo, xôi gà hoặc heo quay, vàng mã, trầu cau, muối gạo.",
            content = p(
                PHAT, CHIN_PHUONG, THAN_LINH,
                "Con kính lạy các vị Thần Tài, Thổ Địa, chư vị Tôn Thần cai quản nơi đây.",
                TIN_CHU,
                "Tín chủ con kinh doanh ngành ………………, tại địa chỉ ………………\n" +
                    "Sau thời gian chuẩn bị, hôm nay chọn ngày lành tháng tốt, tín chủ con làm lễ khai trương " +
                    "cửa hàng (công ty) hiệu ………………\n" +
                    "Cúi xin chư vị chứng giám lòng thành, phù hộ cho việc buôn bán thuận lợi, mua may bán đắt, " +
                    "khách hàng đông đúc, tiền tài vượng tiến, nhân viên hòa thuận, tránh được thị phi, " +
                    "tiểu nhân, kiện tụng.",
                KET
            ),
            note = "Chọn ngày giờ hoàng đạo hợp tuổi chủ cửa hàng. Mở cửa hàng đúng giờ đã chọn, lì xì khách đầu tiên nếu có."
        ),

        // ===================== NHÀ CỬA & XE =====================
        VanKhan(
            id = "dong_tho",
            category = "Nhà cửa & Xe",
            title = "Văn khấn Động thổ (xây nhà, sửa nhà)",
            occasion = "Ngày giờ tốt trước khi bắt đầu đào móng, xây dựng hoặc sửa chữa lớn",
            offerings = "Hương, hoa, đèn nến, trầu cau, rượu, nước, gà luộc, xôi, trái cây, bánh kẹo, vàng mã, muối gạo.",
            content = p(
                PHAT, CHIN_PHUONG,
                "Con kính lạy ngài Đương niên Hành khiển, ngài Bản cảnh Thành hoàng, ngài Bản xứ Thổ địa, " +
                    "chư vị Thần linh cai quản khu đất này.",
                TIN_CHU,
                "Tín chủ con có mảnh đất tại ………………, nay chọn ngày lành tháng tốt, " +
                    "làm lễ động thổ xây dựng (sửa chữa) ngôi nhà.\n" +
                    "Kính xin chư vị cho phép gia đình con được động thổ, thi công đúng giờ, " +
                    "phù hộ cho thợ thầy bình an, công việc xây dựng thuận lợi, đúng tiến độ, " +
                    "tránh mọi tai nạn, rủi ro, hoàn thành tốt đẹp.\n" +
                    "Xin các ngài chứng giám lòng thành.",
                KET
            ),
            note = "Sau khi khấn, người chủ nhà cầm cuốc xới vài nhát đầu ở bốn góc rồi mới giao cho thợ."
        ),
        VanKhan(
            id = "cat_noc",
            category = "Nhà cửa & Xe",
            title = "Văn khấn Cất nóc (thượng lương)",
            occasion = "Khi hoàn thành phần khung, chuẩn bị lợp mái hoặc đổ mái bê tông",
            offerings = "Hương, hoa, đèn nến, rượu, trầu cau, gà luộc, xôi, trái cây, bánh kẹo, vải đỏ, vàng mã.",
            content = p(
                PHAT, CHIN_PHUONG, THAN_LINH,
                "Con kính lạy chư vị Thần linh, Thổ địa, Long mạch cai quản mảnh đất này.",
                TIN_CHU,
                "Gia đình con đang xây dựng ngôi nhà tại ………………, nay đã hoàn thành phần khung, " +
                    "chọn ngày lành tháng tốt làm lễ cất nóc (thượng lương).\n" +
                    "Kính mong chư vị chứng giám lòng thành, phù hộ cho công trình hoàn thành tốt đẹp, " +
                    "nhà cửa vững bền, thợ thầy bình an, gia đình con an cư lạc nghiệp, trên dưới hòa thuận, " +
                    "tài lộc hanh thông.",
                KET
            ),
            note = "Treo vải đỏ hoặc cành lá lên nóc, rắc ít gạo muối. Nên làm đúng giờ hoàng đạo."
        ),
        VanKhan(
            id = "nhap_trach",
            category = "Nhà cửa & Xe",
            title = "Văn khấn Nhập trạch (về nhà mới)",
            occasion = "Ngày giờ tốt khi dọn vào ở nhà mới, chung cư mới hoặc nhà mới sửa xong",
            offerings = "Hương, hoa, đèn nến, trầu cau, rượu, nước, gà luộc, xôi, trái cây, bánh kẹo, vàng mã, gạo, muối, nước, bếp lửa.",
            content = p(
                PHAT, CHIN_PHUONG,
                "Con kính lạy ngài Đương niên Hành khiển, ngài Bản cảnh Thành hoàng, ngài Bản xứ Thổ địa, " +
                    "ngài Thổ công, ngài Long mạch, ngài Táo quân cùng chư vị Thần linh cai quản nơi đây.",
                TIN_CHU,
                "Gia đình chúng con vừa hoàn thành ngôi nhà mới tại địa chỉ trên. Hôm nay chọn ngày lành " +
                    "tháng tốt, làm lễ nhập trạch, dọn về nhà mới.\n" +
                    "Kính mời chư vị Thần linh về chứng giám, cho gia đình con được an cư lạc nghiệp. " +
                    "Cúi xin phù hộ cho cả nhà mạnh khỏe, bình an, hòa thuận, làm ăn tấn tới, " +
                    "tài lộc hanh thông, con cháu học hành giỏi giang.",
                KET
            ),
            note = "Người chủ nhà mang theo bát hương, bàn thờ, gạo, muối, nước, đèn bước vào trước. " +
                "Bật hết đèn, mở cửa sổ, để nhà thoáng đãng."
        ),
        VanKhan(
            id = "mua_xe",
            category = "Nhà cửa & Xe",
            title = "Văn khấn Cúng xe mới",
            occasion = "Khi mua ô tô, xe máy mới, ngày nhận xe hoặc ngày đầu đưa xe về nhà",
            offerings = "Hương, hoa, trái cây, bánh kẹo, rượu, nước, nến, vàng mã; có thể thêm xôi gà.",
            content = p(
                PHAT,
                "Con kính lạy ngài Bản xứ Thổ địa, chư vị Thần linh cai quản khu vực này.\n" +
                    "Con kính lạy các vị Thần cai quản đường xá, giao thông.",
                TIN_CHU,
                "Gia đình con vừa mua chiếc xe (nhãn hiệu ………………, biển số ………………). " +
                    "Hôm nay chọn ngày lành, tín chủ con thiết lễ cúng xe mới, kính dâng hương hoa, lễ vật.\n" +
                    "Cúi xin chư vị phù hộ cho xe đi đường được bình an, tránh tai nạn, va quệt, " +
                    "người lái xe và người đi cùng luôn mạnh khỏe, đi đến nơi về đến chốn, " +
                    "công việc thuận lợi.",
                KET
            ),
            note = "Dù đã cúng, vẫn nên lái xe cẩn thận, tuân thủ luật giao thông, kiểm tra bảo dưỡng định kỳ."
        ),

        // ===================== CƯỚI HỎI & SINH NỞ =====================
        VanKhan(
            id = "gia_tien_cuoi",
            category = "Cưới hỏi & Sinh nở",
            title = "Văn khấn Lễ Gia tiên ngày cưới",
            occasion = "Sáng ngày cưới (nhà trai và nhà gái), cô dâu chú rể bái lạy trước bàn thờ gia tiên",
            offerings = "Hương, hoa, đèn nến, trầu cau, rượu, trà, bánh phu thê, trái cây, xôi gà hoặc mâm cỗ nhỏ.",
            content = p(
                PHAT,
                "Con kính lạy Tổ tiên, ông bà, cha mẹ và các vị hương linh nội ngoại họ ………………",
                "Hôm nay là ngày {NGAY} tháng {THANG} năm {NAM} (âm lịch).\n" +
                    "Gia đình con là: {TEN}, ngụ tại ………………\n" +
                    "Nhân ngày vu quy (tân hôn) của con ……………… và ………………, chúng con sắm lễ " +
                    "hương hoa, trầu cau, trà rượu, dâng lên trước án, kính báo cùng gia tiên.",
                "Cúi xin Tổ tiên chứng giám, phù hộ cho đôi trẻ trăm năm hạnh phúc, đầu bạc răng long, " +
                    "hòa thuận yêu thương, sớm có con cái, hiếu thảo với cha mẹ, làm ăn thuận lợi, " +
                    "xây dựng gia đình êm ấm.",
                "Con xin kính lễ. Cẩn cáo!"
            ),
            note = "Nhà gái cúng gia tiên trước khi cô dâu xuất giá, nhà trai cúng khi rước dâu về. " +
                "Điền đúng tên cô dâu, chú rể."
        ),
        VanKhan(
            id = "day_thang",
            category = "Cưới hỏi & Sinh nở",
            title = "Văn khấn Đầy tháng, đầy cữ cho bé",
            occasion = "Khi bé tròn một tháng tuổi, cúng mười hai Bà Mụ và gia tiên",
            offerings = "Hương, hoa, trái cây, xôi, chè, bánh kẹo, 12 bộ quần áo giấy nhỏ hoặc 12 chén chè (cúng mười hai Bà Mụ), rượu, nước.",
            content = p(
                PHAT,
                "Con kính lạy mười hai Bà Mụ, ngài Thổ địa, chư vị Thần linh cai quản gia đình.\n" +
                    "Con kính lạy Tổ tiên, ông bà nội ngoại.",
                TIN_CHU,
                "Nhân ngày đầy tháng (đầy cữ) của cháu ………………, sinh ngày … tháng … năm …, " +
                    "tín chủ con sắm lễ hương hoa, xôi chè, dâng lên trước án.\n" +
                    "Cảm tạ mười hai Bà Mụ và Tổ tiên đã che chở cho mẹ tròn con vuông. " +
                    "Cúi xin phù hộ cho cháu mạnh khỏe, hay ăn chóng lớn, dễ nuôi, ngủ ngoan, " +
                    "thông minh, mẹ khỏe sữa nhiều, gia đình hạnh phúc.",
                "Con xin kính lễ. Cẩn cáo!"
            ),
            note = "Nên cúng đúng ngày bé tròn tháng hoặc sớm hơn một ngày. Có thể làm lễ nhỏ trong gia đình, không cần cầu kỳ."
        ),
        VanKhan(
            id = "thoi_noi",
            category = "Cưới hỏi & Sinh nở",
            title = "Văn khấn Thôi nôi (đầy năm)",
            occasion = "Khi bé tròn một tuổi, lễ thôi nôi, đặt bé bốc đồ vật",
            offerings = "Hương, hoa, xôi, gà luộc, chè, bánh kẹo, trái cây, rượu, nước, mâm đồ vật để bé bốc (sách, bút, tiền...).",
            content = p(
                PHAT,
                "Con kính lạy mười hai Bà Mụ, ngài Thổ địa, chư vị Thần linh.\n" +
                    "Con kính lạy Tổ tiên, ông bà nội ngoại.",
                TIN_CHU,
                "Nhân ngày thôi nôi (tròn một tuổi) của cháu ………………, sinh ngày … tháng … năm …, " +
                    "tín chủ con sắm lễ hương hoa, xôi gà, dâng lên trước án.\n" +
                    "Cảm tạ Tổ tiên và chư vị đã che chở cho cháu được khỏe mạnh đến hôm nay. " +
                    "Cúi xin tiếp tục phù hộ cho cháu hay ăn chóng lớn, thông minh, ngoan ngoãn, " +
                    "học hành giỏi giang, cả gia đình bình an, hạnh phúc.",
                "Con xin kính lễ. Cẩn cáo!"
            ),
            note = "Sau lễ cúng có thể làm tiệc thôi nôi, cho bé bốc đồ vật vui vẻ."
        ),

        // ===================== CHÙA, ĐỀN & SAO HẠN =====================
        VanKhan(
            id = "le_chua",
            category = "Chùa, Đền & Sao hạn",
            title = "Văn khấn Lễ chùa (Tam Bảo)",
            occasion = "Khi đi lễ chùa, cầu bình an, sám hối, đầu năm hoặc mùng 1, rằm",
            offerings = "Hương, hoa, trái cây, bánh kẹo chay, nước; lễ chay thanh tịnh.",
            content = p(
                PHAT,
                "Con lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.\n" +
                    "Nam mô Bổn sư Thích Ca Mâu Ni Phật.\n" +
                    "Nam mô A Di Đà Phật.\n" +
                    "Nam mô Quán Thế Âm Bồ Tát.\n" +
                    "Nam mô Đại Thế Chí Bồ Tát.\n" +
                    "Nam mô Địa Tạng Vương Bồ Tát.",
                TIN_CHU,
                "Tín chủ con thành tâm đến Thiền môn lễ Phật, dâng hương hoa, lễ vật thanh tịnh.\n" +
                    "Con xin sám hối những lỗi lầm đã qua, nguyện từ nay giữ tâm trong sạch, làm việc thiện, " +
                    "sống hiếu thảo, hòa thuận.\n" +
                    "Cúi xin Đức Phật, chư vị Bồ Tát từ bi gia hộ cho gia đình con bình an, mạnh khỏe, " +
                    "tai qua nạn khỏi, công việc hanh thông, con cháu thảo hiền.",
                "Nam mô A Di Đà Phật! Nam mô A Di Đà Phật! Nam mô A Di Đà Phật!"
            ),
            note = "Vào chùa nên ăn mặc kín đáo, nói nhỏ nhẹ. Lễ chính điện Đức Phật trước, sau đó mới lễ Mẫu, Thánh, Tổ."
        ),
        VanKhan(
            id = "le_den",
            category = "Chùa, Đền & Sao hạn",
            title = "Văn khấn Lễ đền, miếu, đình (Thành hoàng)",
            occasion = "Khi đi lễ đền, miếu, đình làng cầu bình an, cầu tài lộc",
            offerings = "Hương, hoa, trầu cau, rượu, nước, trái cây, bánh kẹo, vàng mã; lễ mặn hoặc chay tùy nơi.",
            content = p(
                PHAT,
                "Con lạy chín phương Trời, mười phương Chư Phật.\n" +
                    "Con kính lạy Đức Thánh, chư vị Thần linh, ngài Bản cảnh Thành hoàng và các vị Tôn thần " +
                    "ngự tại đền (miếu, đình) này.",
                TIN_CHU,
                "Hôm nay tín chủ con thành tâm đến nơi cửa đền, sắm lễ hương hoa, lễ vật, dâng lên trước điện.\n" +
                    "Kính mong các ngài chứng giám lòng thành, phù hộ cho gia đình chúng con mạnh khỏe, " +
                    "bình an, công danh thuận lợi, làm ăn phát đạt, con cháu hiếu thảo, " +
                    "tai qua nạn khỏi, vạn sự như ý.",
                "Chúng con xin kính cẩn tâu trình. Cẩn cáo!"
            ),
            note = "Mỗi đền thờ vị thần khác nhau, bạn có thể thay phần Đức Thánh bằng tên vị được thờ. " +
                "Khấn trước ở ban chính rồi mới đến các ban khác."
        ),
        VanKhan(
            id = "cung_sao",
            category = "Chùa, Đền & Sao hạn",
            title = "Văn khấn Cúng sao giải hạn",
            occasion = "Ngày vía sao chiếu mệnh hằng tháng (đầu năm là phổ biến), tại nhà hoặc chùa",
            offerings = "Hương, hoa, đèn nến, bài vị sao, gạo, muối, trái cây, bánh kẹo, rượu, nước, vàng mã; số đèn nến theo từng sao.",
            content = p(
                PHAT,
                "Con kính lạy Đức Nam Tào, Bắc Đẩu, chư vị Tinh quân.\n" +
                    "Con kính lạy Đức Tinh quân (…………………) chiếu mệnh.",
                TIN_CHU,
                "Năm nay tín chủ con tuổi ………………, gặp sao ……………… chiếu mệnh. " +
                    "Nhân ngày vía sao, tín chủ con sắm sửa lễ vật, hương hoa, đèn nến, bài vị, " +
                    "thành tâm cúng sao giải hạn.\n" +
                    "Cúi xin các ngài giải trừ vận hạn, tai ương, giảm nhẹ điều xấu, tăng thêm điều tốt, " +
                    "phù hộ cho con và gia đình bình an, mạnh khỏe, công việc thuận lợi, tài lộc hanh thông.",
                KET
            ),
            note = "Ngày vía các sao âm lịch: La Hầu 8, Thổ Tú 19, Thủy Diệu 21, Thái Bạch 15, Thái Dương 27, " +
                "Vân Hán 29, Kế Đô 18, Thái Âm 26, Mộc Đức 25. Việc cúng sao mang tính tín ngưỡng, hãy làm vừa sức."
        )
    )
}
