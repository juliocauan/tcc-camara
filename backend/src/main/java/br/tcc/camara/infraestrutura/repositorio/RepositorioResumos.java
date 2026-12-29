package br.tcc.camara.infraestrutura.repositorio;

import br.tcc.camara.dominio.modelo.ResumoLinguagemSimples;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioResumos extends JpaRepository<ResumoLinguagemSimples, Long> {
}
