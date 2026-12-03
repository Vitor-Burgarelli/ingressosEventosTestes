package ingressos;

import java.time.LocalDateTime;

public class RelogioSistema implements Relogio {
    @Override
    public LocalDateTime agora() { return LocalDateTime.now(); }
}
