package service;

import domain.AgentDeVanzari;
import repository.AgentDBRepository;

public class AgentService {
    private final AgentDBRepository agentRepository;

    public AgentService(AgentDBRepository agentRepository) {
        this.agentRepository = agentRepository;
    }

    public boolean autentificare(String nume, String parola) {
        AgentDeVanzari agent = agentRepository.findByCredentials(nume, parola);
        return agent != null && agent.getParola().equals(parola);
    }

    public AgentDeVanzari getAgentByEmail(String nume, String parola) {
        return agentRepository.findByCredentials(nume, parola);
    }
}
