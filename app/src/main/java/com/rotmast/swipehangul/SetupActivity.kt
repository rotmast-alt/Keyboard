package com.rotmast.swipehangul

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.view.inputmethod.InputMethodManager
import com.rotmast.swipehangul.ime.KeyboardPrefs
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView

/** 키보드 활성화 안내와 테스트 입력창, 사용법을 보여주는 화면. */
class SetupActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (20 * resources.displayMetrics.density).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad * 2, pad, pad)
        }

        root.addView(TextView(this).apply {
            text = "스와이프 한글 키보드"
            textSize = 26f
            gravity = Gravity.START
        })

        root.addView(text("1. 아래 버튼으로 설정을 열고 '스와이프 한글 키보드'를 켜세요."))
        root.addView(Button(this).apply {
            text = "키보드 설정 열기"
            setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        })

        root.addView(text("2. 입력 방법을 '스와이프 한글 키보드'로 바꾸세요."))
        root.addView(Button(this).apply {
            text = "입력 방법 선택"
            setOnClickListener {
                getSystemService(InputMethodManager::class.java).showInputMethodPicker()
            }
        })

        root.addView(text("설정"))
        val prefs = getSharedPreferences(KeyboardPrefs.FILE, MODE_PRIVATE)
        root.addView(Switch(this).apply {
            text = "5줄 모드 (ㅋ ㅌ ㅊ ㅍ ㅎ 줄 추가)"
            textSize = 16f
            isChecked = prefs.getBoolean(KeyboardPrefs.FIVE_ROWS, false)
            setOnCheckedChangeListener { _, checked ->
                prefs.edit().putBoolean(KeyboardPrefs.FIVE_ROWS, checked).apply()
            }
        }, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))

        root.addView(text("3. 여기서 바로 써 보세요."))
        root.addView(EditText(this).apply {
            hint = "여기를 눌러 입력"
            minLines = 3
        }, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))

        root.addView(text(USAGE).apply { textSize = 15f })

        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun text(s: String) = TextView(this).apply {
        text = s
        textSize = 16f
        setPadding(0, (16 * resources.displayMetrics.density).toInt(), 0, 0)
    }

    private companion object {
        val USAGE = """
            사용법

            전체선택 설정     기호  ㄱ  ㄴ  ㄷ  ⌫
            잘라내기 숫자     모음  ㄹ  ㅁ  ㅇ  !
            붙여넣기 되돌리기 123   ㅂ  ㅅ  ㅈ  .
            한/영    (        )     ←  ␣  →  ↵

            • 자음 키를 밀면 그 방향의 모음이 붙습니다.
                ↖ㅔ   ↑ㅗ   ↗ㅐ
                ←ㅓ   ㄱ    →ㅏ
                ↙ㅡ   ↓ㅜ   ↘ㅣ
              예) ㄱ을 →로 밀면 '가', ↓로 밀면 '구'

            • 밀었다가 자음으로 되돌아오면 ㅑ ㅕ ㅛ ㅠ ㅒ ㅖ, ㅡ는 ㅢ
              예) ㄱ에서 →로 갔다가 돌아오면 '갸', ↙로 갔다가 돌아오면 '긔'

            • 첫 모음 자리에 갔다가 둘째 모음 자리로 옮기면 겹모음
              ㅗ자리→ㅏ자리 ㅘ   ㅗ→ㅐ ㅙ   ㅗ→ㅣ ㅚ
              ㅜ자리→ㅓ자리 ㅝ   ㅜ→ㅔ ㅞ   ㅜ→ㅣ ㅟ   ㅡ→ㅣ ㅢ

            • 오타 교정: 모음을 밀어 넣으면 키보드 위에 옆 방향 모음 후보가 뜹니다.
              예) '어'를 치면 '에 · 으', '와'를 치면 '왜 · 외'. 누르면 모음만 바뀌고, 다시 누르면 되돌아갑니다.

            • 자음을 탭하면 받침. 다른 자음을 이어 탭하면 겹받침(ㄳ, ㄺ …)

            • 자음을 두 칸 옆 자음 키까지 끌면 거센소리
              ㄱ→ㄷ = ㅋ   ㄷ→ㄱ = ㅌ   ㅂ→ㅈ = ㅍ   ㅈ→ㅂ = ㅊ   ㅇ→ㄹ = ㅎ
            • 두 칸 아래/위 자음 키까지 끌면 된소리
              ㄱ→ㅂ = ㄲ   ㄷ→ㅈ = ㄸ   ㅂ→ㄱ = ㅃ   ㅈ→ㄷ = ㅉ   ㅅ→ㄴ = ㅆ
            • 끈 뒤에 이어서 밀면 모음이 붙습니다. 예) ㄱ→ㄷ 끈 뒤 ↓ = 쿠
            • 자음을 잠깐 누르고 있다가 밀거나 떼도 거센소리 (ㅅ은 ㅆ)

            • 반복: → 키를 위로 밀기. ㅈ까지 1번, ㅇ까지 2번, ㄷ까지 3번
              앞 글자를 그대로 반복합니다 (가에서 3칸 = 가가가가, ㅋ에서 2칸 = ㅋㅋㅋ)
            • 123: 숫자 자판
            • 모음 키를 밀면 모음만 입력 (ㅠㅠ, ㅡㅡ)
            • 숫자 키: 탭하면 5, 전화 키패드처럼 밀기
                ↖1  ↑2  ↗3
                ←4  탭5 →6
                ↙7  ↓8  ↘9    ↓ 길게 밀면 0
              길게 누르면 숫자판 (왼쪽 열: 붙여넣기 · 기호 · ABC · 한글)
            • 영문 자판 맨 위에 숫자 줄
            • . 키를 위로 밀면 ?, 아래로 밀면 엔터, 왼쪽으로 밀면 "
            • ! 키를 위로 밀면 &, 아래로 밀면 /, 왼쪽으로 밀면 '
            • ( 위로 밀면 ~, ) 위로 밀면 ,
            • 잘라내기를 오른쪽으로 밀면 복사
            • 한/영: 스와이프 한글 → 영문 쿼티 → 한글 쿼티 → 영문 쿼티 …
              쿼티에서 한/영을 오른쪽으로 밀면 스와이프 한글로 돌아옵니다
            • 쿼티의 기호 키: 쿼티 모양 그대로 기호 자판. ⇧ 자리 넘기기로 다음 기호 묶음, 123은 숫자 자판
            • 기호: 자음 9칸이 기호로 바뀝니다. 기호 자리의 넘기기로 다음 묶음, 맨 아래 왼쪽 한글로 돌아가기
            • 되돌리기: 직전 입력 취소 (지원하는 앱에서)
            • ← → 키로 커서 이동 (누르고 있으면 계속)
            • 전체선택 · 잘라내기(→복사) · 붙여넣기 키로 편집
            • 스페이스를 좌우로 밀면 커서 이동, ⌫를 왼쪽으로 밀면 단어 지우기
            • 설정 키: 이 화면을 엽니다 (5줄 모드 켜기/끄기)
        """.trimIndent()
    }
}
