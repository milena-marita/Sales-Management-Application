package repository;

import domain.AgentDeVanzari;

import java.util.ArrayList;
import java.util.List;

public class AgentRepository {
    private final List<AgentDeVanzari> agenti = new ArrayList<>();

    public void addAgent(AgentDeVanzari agent) {
        if (agent != null) {
            agenti.add(agent);
        } else {
            throw new IllegalArgumentException("Agentul nu poate fi null!");
        }
    }

    public List<AgentDeVanzari> getAllAgents() {
        return new ArrayList<>(agenti);
    }

    public AgentRepository() {
        agenti.add(new AgentDeVanzari("agent1", "parola123"));
        agenti.add(new AgentDeVanzari("agent2", "parola456"));
    }

    public AgentDeVanzari findByCredentials(String nume, String parola) {
        for (AgentDeVanzari agent : agenti) {
            if (agent.getNume().equals(nume) && agent.getParola().equals(parola)) {
                return agent;
            }
        }
        return null;
    }

    public AgentDeVanzari findByName(String nume) {
        for (AgentDeVanzari agent : agenti) {
            if (agent.getNume().equals(nume)) {
                return agent;
            }
        }
        return null;
    }

    public void deleteAgent(String nume) {
        agenti.removeIf(agent -> agent.getNume().equals(nume));
    }
}
