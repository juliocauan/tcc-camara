package br.tcc.camara.infraestrutura.repositorio;

import br.tcc.camara.dominio.modelo.ConsultaRecente;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RepositorioConsultasRecentes extends JpaRepository<ConsultaRecente, Long> {
    List<ConsultaRecente> findAllByOrderByConsultadaEmDesc(Limit limite);
}
