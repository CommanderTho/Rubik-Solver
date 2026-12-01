package com.rubik.solver.core.design

import com.rubik.solver.core.model.CubeColor
import com.rubik.solver.core.model.CubeFace
import com.rubik.solver.core.model.SolvabilityIssue

object StringsVi : AppStrings {

    override val appName = "Rubik Solver 3D"
    override val settingsTitle = "Cài đặt"
    override val settingsSubtitle = "Tùy chỉnh kiểu giao diện và ngôn ngữ"
    override val settingsButtonDescription = "Mở cài đặt"
    override val appearanceSection = "Kiểu giao diện"
    override val languageSection = "Ngôn ngữ"
    override val themeClassicTitle = "Cổ điển"
    override val themeClassicDescription = "Material 3 tối giản, độ tương phản cao"
    override val themeGlassTitle = "Glassmorphism"
    override val themeGlassDescription = "Bề mặt kính mờ trên nền gradient"
    override val done = "Xong"
    override val cancel = "Hủy"
    override val reset = "Đặt lại"

    override val resetCubeTitle = "Đặt lại khối Rubik"
    override fun resetCubeMessage(scannedFaces: Int) =
        "Bạn có chắc muốn xóa tất cả $scannedFaces mặt đã chụp và bắt đầu quét lại từ đầu không?"

    override val scanAllFacesDone = "Đã quét đủ 6/6 mặt! Chạm \"Sửa (6/6)\" để kiểm tra & giải."
    override val scanInitialInstruction = "Chụp một mặt bất kỳ — App sẽ tự nhận diện và hướng dẫn tiếp"
    override fun scanManualInstruction(face: String) =
        "Đang chọn thủ công: $face — Nhấn nút chụp để xác nhận"
    override fun scanRetakeInstruction(face: String) = "Chụp lại $face — Nhấn nút chụp"
    override fun captureFailed(detail: String) = "Không thể nhận diện ảnh: $detail"
    override val retakeFace = "Chụp lại"
    override fun editFaces(scanned: Int) = "Sửa ($scanned/6)"
    override val toggleFlashlight = "Bật/tắt đèn flash"
    override val captureRubikFace = "Chụp mặt Rubik"
    override val glareWarning = "Phát hiện phản quang mạnh — nghiêng nhẹ khối Rubik để tránh chói."
    override val lowLightWarning = "Ánh sáng yếu — hãy bật đèn Flash hoặc kiểm tra lại màu sau khi chụp."
    override val cameraPermissionTitle = "Cần quyền Camera để quét 6 mặt Rubik"
    override val cameraPermissionDescription =
        "Bạn cũng có thể nhập trực tiếp bảng màu 2D nếu thiết bị không có camera."
    override val grantCameraPermission = "Cấp quyền Camera"
    override val switchToManualEntry = "Chuyển sang Nhập màu Thủ công"
    override fun faceCounter(face: String, scanned: Int) = "$face ($scanned/6)"
    override fun scanProgress(scanned: Int, total: Int) = "$scanned/$total mặt"

    override fun faceName(face: CubeFace): String = when (face) {
        CubeFace.UP -> "Mặt Trên (Trắng)"
        CubeFace.RIGHT -> "Mặt Phải (Đỏ)"
        CubeFace.FRONT -> "Mặt Trước (Xanh lá)"
        CubeFace.DOWN -> "Mặt Dưới (Vàng)"
        CubeFace.LEFT -> "Mặt Trái (Cam)"
        CubeFace.BACK -> "Mặt Sau (Xanh dương)"
    }

    override fun faceShortName(face: CubeFace): String = when (face) {
        CubeFace.UP -> "Trên"
        CubeFace.RIGHT -> "Phải"
        CubeFace.FRONT -> "Trước"
        CubeFace.DOWN -> "Dưới"
        CubeFace.LEFT -> "Trái"
        CubeFace.BACK -> "Sau"
    }

    override fun faceOrientationHint(face: CubeFace): String = when (face) {
        CubeFace.UP -> "Tâm TRẮNG: Cạnh trên là XANH DƯƠNG, cạnh dưới là XANH LÁ"
        CubeFace.RIGHT -> "Tâm ĐỎ: Cạnh trên là TRẮNG, cạnh phải là XANH DƯƠNG"
        CubeFace.FRONT -> "Tâm XANH LÁ: Cạnh trên là TRẮNG, cạnh phải là ĐỎ"
        CubeFace.DOWN -> "Tâm VÀNG: Cạnh trên là XANH LÁ, cạnh dưới là XANH DƯƠNG"
        CubeFace.LEFT -> "Tâm CAM: Cạnh trên là TRẮNG, cạnh phải là XANH LÁ"
        CubeFace.BACK -> "Tâm XANH DƯƠNG: Cạnh trên là TRẮNG, cạnh phải là CAM"
    }

    override fun colorName(color: CubeColor): String = when (color) {
        CubeColor.WHITE -> "Trắng"
        CubeColor.YELLOW -> "Vàng"
        CubeColor.RED -> "Đỏ"
        CubeColor.ORANGE -> "Cam"
        CubeColor.GREEN -> "Xanh lá"
        CubeColor.BLUE -> "Xanh dương"
    }

    override fun promptPlaceFace(face: String) = "Đưa $face vào khung và chụp"
    override fun promptRotateLeft(face: String) = "Xoay khối sang TRÁI 90° theo mũi tên ➔ Chụp $face"
    override fun promptRotateRight(face: String) = "Xoay khối sang PHẢI 90° theo mũi tên ➔ Chụp $face"
    override fun promptTiltDown(face: String) = "Nghiêng khối XUỐNG 90° theo mũi tên ➔ Chụp $face"
    override fun promptTiltUp(face: String) = "Nghiêng khối LÊN 90° theo mũi tên ➔ Chụp $face"
    override fun promptFlip180(face: String) = "Lật ngược khối 180° theo mũi tên ➔ Chụp $face"
    override fun promptGreenThenTiltDown(face: String) =
        "Xoay về mặt XANH LÁ rồi nghiêng XUỐNG ➔ Chụp $face"
    override fun promptGreenThenTiltUp(face: String) =
        "Xoay về mặt XANH LÁ rồi nghiêng LÊN ➔ Chụp $face"

    override val editorTitle = "Kiểm tra & Sửa màu 2D"
    override val backToScanner = "Quay lại quét"
    override val loadSampleScramble = "Tạo trạng thái mẫu"
    override val clearAll = "Xóa tất cả"
    override fun searchTimeLabel(seconds: Int) = "Thời gian tìm kiếm: ${seconds}s"
    override val searchSpeedFast = "Nhanh (≤21 bước)"
    override val searchSpeedBalanced = "Chuẩn (≤20 bước)"
    override val searchSpeedOptimal = "Tối ưu (≤19 bước)"
    override val searchSpeedShortest = "Ngắn nhất có thể"
    override val solvingKociemba = "Đang tìm lời giải Kociemba..."
    override val solveAndView3d = "Giải Rubik & Xem 3D"
    override fun invalidStickerCount(filled: Int) = "Chưa hợp lệ ($filled/54 ô)"
    override val cubeNetTitle = "Sơ đồ 6 mặt (Chạm vào một mặt để phóng to & sửa)"
    override fun editingFace(face: String) = "Chỉnh sửa: $face"
    override val resetToSolved = "Mặc định đã giải"
    override val colorPaletteTitle = "Bảng màu mẫu (Chọn màu rồi chạm vào ô cần sửa)"
    override val validStateBanner = "Trạng thái hợp lệ (54/54 ô, mỗi màu đúng 9 ô & đủ điều kiện giải)."
    override val invalidStateBanner = "Chưa thể giải — vui lòng kiểm tra lại:"
    override fun centerStickerLabel(symbol: String) = "Tâm $symbol"
    override fun colorCountLabel(count: Int) = "$count/9"

    override fun incompleteStickers(missing: Int, filled: Int) =
        "Còn thiếu $missing ô màu ($filled/54 ô đã điền)."
    override fun duplicateCenters(colors: String) =
        "Màu tâm (ô giữa) bị trùng: $colors. Mỗi mặt phải có 1 màu tâm riêng."
    override fun invalidColorCounts(detail: String) = "Mỗi màu cần đúng 9 ô ($detail)."
    override fun colorCountEntry(color: String, count: Int) = "$color: $count/9"

    override fun solvabilityMessage(issue: SolvabilityIssue): String = when (issue) {
        SolvabilityIssue.INVALID_LENGTH -> "Chuỗi trạng thái phải đủ 54 ký tự."
        SolvabilityIssue.COLOR_COUNT_MISMATCH ->
            "Số lượng màu trên mỗi mặt không đồng đều (cần đúng 9 ô mỗi màu)."
        SolvabilityIssue.INVALID_EDGES -> "Thiếu hoặc sai định dạng cạnh (không đủ 12 cạnh hợp lệ)."
        SolvabilityIssue.EDGE_FLIP_PARITY -> "Lỗi lật cạnh (edge parity): Có cạnh bị lật ngược không thể giải được."
        SolvabilityIssue.INVALID_CORNERS -> "Thiếu hoặc sai định dạng góc (không đủ 8 góc hợp lệ)."
        SolvabilityIssue.CORNER_TWIST_PARITY -> "Lỗi xoay góc (corner twist): Có góc bị xoay sai chiều."
        SolvabilityIssue.PERMUTATION_PARITY ->
            "Lỗi hoán vị chẵn/lẻ (permutation parity): Hai viên bị đổi chỗ vật lý."
        SolvabilityIssue.UNKNOWN -> "Trạng thái Rubik không hợp lệ về mặt vật lý."
    }

    override val solverDepthLimit = "Quá giới hạn độ sâu tìm kiếm."
    override val solverTimeout = "Hết thời gian tìm lời giải, vui lòng thử lại."
    override fun solverUnknown(detail: String) = "Không thể giải khối Rubik ($detail)."

    override val solver3dTitle = "Mô phỏng Lời giải 3D"
    override val alreadySolved = "Khối Rubik đã ở trạng thái giải!"
    override fun solutionSummary(steps: Int, durationMs: Long) =
        "Tổng $steps bước • Kociemba (${durationMs} ms)"
    override fun stepProgress(current: Int, total: Int) = "Bước $current / $total"
    override fun nextMoveHint(notation: String) = "Bước tiếp theo: $notation • Nhấn Play để bắt đầu"
    override val progressLabel = "Tiến trình"
    override val solutionCompleted = "Hoàn thành! Khối Rubik đã được giải."
    override val gestureHint = "Kéo để xoay góc nhìn • Chụm để phóng to/thu nhỏ"
    override val resetFromStart = "Đặt lại từ đầu"
    override val previousStep = "Bước trước"
    override val nextStep = "Bước tiếp theo"
    override val pausePlayback = "Tạm dừng"
    override val playPlayback = "Phát tự động"
    override val back = "Quay lại"
    override fun moveClockwise(face: String) = "Xoay mặt $face theo chiều kim đồng hồ 90°"
    override fun moveCounterClockwise(face: String) = "Xoay mặt $face ngược chiều kim đồng hồ 90°"
    override fun moveHalfTurn(face: String) = "Xoay mặt $face 180°"
}
