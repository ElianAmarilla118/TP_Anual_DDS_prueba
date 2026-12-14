package com.grupo10.servicio_donaciones.repositorios;

import com.grupo10.servicio_donaciones.donaciones.dominio.donacion.DonacionAsignada;
import com.grupo10.servicio_donaciones.donaciones.dominio.entidad.EntidadBeneficiaria;
import com.grupo10.servicio_donaciones.donaciones.dominio.necesidad.Necesidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RepoEntidades extends JpaRepository<EntidadBeneficiaria, Long> {
    @Query("SELECT e FROM EntidadBeneficiaria e " +
            "WHERE LOWER(TRIM(e.correoUsuario)) = LOWER(TRIM(:correo))")
    Optional<EntidadBeneficiaria> findByCorreoUsuarioIgnoreCase(@Param("correo") String correo);

    @Query("SELECT n FROM Necesidad n " + "JOIN FETCH n.entidadBeneficiaria " + " where n.entidadBeneficiaria.id = :idEntidad")
    List<Necesidad> findNecesidades(@Param("idEntidad") Long idEntidad);

    @Query("SELECT da from DonacionAsignada da " +
            "JOIN FETCH da.necesidadResuelta nr " +
            "JOIN FETCH nr.entidadBeneficiaria " +
            "where nr.entidadBeneficiaria.id = :idEntidad")
    List<DonacionAsignada> findDonacionesAsignadasByIdEntidad(@Param("idEntidad") Long idEntidad);


    @Query("SELECT n FROM Necesidad n where n.id = :idNecesidad")
    Optional<Necesidad> findNecesidadById(@Param("idNecesidad") Long idNecesidad);


}
