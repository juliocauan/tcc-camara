package br.tcc.camara.infraestrutura.repositorio;

import br.tcc.camara.dominio.modelo.ProposicaoAcompanhada;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RepositorioProposicoesAcompanhadas extends JpaRepository<ProposicaoAcompanhada, Long> {
    List<ProposicaoAcompanhada> findAllByOrderByAcompanhadaDesdeDesc();
}
