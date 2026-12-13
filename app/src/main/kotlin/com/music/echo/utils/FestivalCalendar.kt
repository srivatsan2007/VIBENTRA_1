package echo.music.iad1tya.utils

import java.time.LocalDate
import java.time.Month

/**
 * Days the app celebrates: the developer's birthday, New Year and Pongal. Each event shows a
 * notification once and a confetti party on the main screen.
 */
enum class FestivalEvent(
  val prefsKey: String,
  val title: String,
  val message: String,
  val notificationId: Int,
) {
  NEW_YEAR(
    prefsKey = "has_shown_new_year_notification",
    title = "Happy New Year from Vibentra!",
    message = "Wishing you a musical year ahead.",
    notificationId = 1013,
  ),
  PONGAL(
    prefsKey = "has_shown_pongal_notification",
    title = "Happy Pongal from Vibentra!",
    message = "Wishing you a happy Pongal.",
    notificationId = 1015,
  ),
  DEVELOPER_BIRTHDAY(
    prefsKey = "has_shown_birthday_notification",
    title = "Happy Birthday SRIVATSAN R!",
    message = "Today is the developer's birthday!",
    notificationId = 1014,
  );

  fun matches(date: LocalDate): Boolean =
    when (this) {
      NEW_YEAR -> date.month == Month.JANUARY && date.dayOfMonth == 1
      PONGAL -> date.month == Month.JANUARY && date.dayOfMonth == 14
      DEVELOPER_BIRTHDAY -> date.month == Month.DECEMBER && date.dayOfMonth == 10
    }

  companion object {
    fun today(): List<FestivalEvent> {
      val date = LocalDate.now()
      return values().filter { it.matches(date) }
    }
  }
}
