package repository;

import domain.Comanda;

import java.util.ArrayList;
import java.util.List;

public class ComandaRepository {
    private final List<Comanda> comenzi = new ArrayList<>();

    public void addComanda(Comanda comanda) {
        comenzi.add(comanda);
    }

    public List<Comanda> findAll() {
        return new ArrayList<>(comenzi);
    }
}
