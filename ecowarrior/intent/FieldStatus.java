package intent;

/**
 * Representasi status kondisi petak lahan pada lapisan {@code intent}/snapshot.
 *
 * <p>Mencerminkan nilai {@code model.FieldState} agar lapisan tampilan tidak perlu
 * mengimpor kelas dari paket {@code model} secara langsung.
 */
public enum FieldStatus {
    HEALTHY, BURNING, BURNT
}
