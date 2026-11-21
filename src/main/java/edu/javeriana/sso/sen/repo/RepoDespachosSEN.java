package edu.javeriana.sso.sen.repo;

import edu.javeriana.sso.sen.model.Despacho;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepoDespachosSEN extends JpaRepository<Despacho, String> {
}
