package com.grupo10.servicio_donaciones.repositorios;

import com.grupo10.servicio_donaciones.donaciones.dominio.donante.Donante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface RepoDonantes extends JpaRepository<Donante, Long> {
    @Query("SELECT LOWER(m.correoElectronico) FROM Donante d JOIN d.mediosDeContacto m WHERE m.correoElectronico IS NOT NULL")
    Set<String> findAllCorreosSet();

    @Query("SELECT DISTINCT d FROM Donante d " +
            "WHERE LOWER(TRIM(d.correoUsuario)) = LOWER(TRIM(:correo))")
    Optional<Donante> buscarPorCorreoIgnoreCase(@Param("correo") String correo);

    List<Donante> findByMediosDeContactoCorreoElectronicoIn(List<String> correos);

    @Query("SELECT d FROM Donante d JOIN d.persona p JOIN p.documento doc WHERE doc.tipoDocumento = :tipoD AND doc.documento = :doc")
    Optional<Donante> findByDoc(@Param("tipoD") String tipoD, @Param("doc") String doc);


    @Query("SELECT d from Donante d LEFT JOIN FETCH d.donaciones where d.id = :id")
    Optional<Donante> findByIdWithDonaciones(@Param("id") Long id);
}
