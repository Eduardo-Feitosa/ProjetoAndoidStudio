package com.example.projetoplane.entities;

import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;

public class Relatorio extends RealmObject {
    @PrimaryKey
    private long id;
    private String nomeOportunidade;
    private String observacoes;
    private double lucro;
    private String envolvidos;

    // Relacionamento com usuário
    private Usuario usuario;

    // Getters e Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNomeOportunidade()
    {
        return nomeOportunidade;
    }
    public void setNomeOportunidade(String nomeOportunidade)
    {
        this.nomeOportunidade = nomeOportunidade;
    }
    public String getObservacoes()
    {
        return observacoes;
    }
    public void setObservacoes(String observacoes)
    {
        this.observacoes = observacoes;
    }
    public double getLucro()
    {
        return lucro;
    }
    public void setLucro(double lucro)
    {
        this.lucro = lucro;
    }
    public String getEnvolvidos()
    {
        return envolvidos;
    }
    public void setEnvolvidos(String envolvidos)
    {
        this.envolvidos = envolvidos;
    }

    public Usuario getUsuario()
    {
        return usuario;
    }
    public void setUsuario(Usuario usuario)
    {
        this.usuario = usuario;
    }
}
