package br.com.cardapio.adapters.out.persistence.dynamodb.item;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

@DynamoDbBean
public class EstabelecimentoItem {
    private String estabelecimentoId;
    private String nomeRazaoSocial;
    private String cpfCnpj;
    private String nomeResponsavel;
    private String telefone;
    private String whatsapp;
    private String enderecoLogradouro;
    private String enderecoBairro;
    private String enderecoCidade;
    private String enderecoCodigoPostal;
    private String publicSlug;

    @DynamoDbPartitionKey
    @DynamoDbAttribute("estabelecimento_id")
    public String getEstabelecimentoId() {
        return estabelecimentoId;
    }

    public void setEstabelecimentoId(String estabelecimentoId) {
        this.estabelecimentoId = estabelecimentoId;
    }

    @DynamoDbAttribute("nome_razao_social")
    public String getNomeRazaoSocial() {
        return nomeRazaoSocial;
    }

    public void setNomeRazaoSocial(String nomeRazaoSocial) {
        this.nomeRazaoSocial = nomeRazaoSocial;
    }

    @DynamoDbAttribute("cpf_cnpj")
    public String getCpfCnpj() {
        return cpfCnpj;
    }

    public void setCpfCnpj(String cpfCnpj) {
        this.cpfCnpj = cpfCnpj;
    }

    @DynamoDbAttribute("nome_responsavel")
    public String getNomeResponsavel() {
        return nomeResponsavel;
    }

    public void setNomeResponsavel(String nomeResponsavel) {
        this.nomeResponsavel = nomeResponsavel;
    }

    @DynamoDbAttribute("telefone")
    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    @DynamoDbAttribute("whatsapp")
    public String getWhatsapp() {
        return whatsapp;
    }

    public void setWhatsapp(String whatsapp) {
        this.whatsapp = whatsapp;
    }

    @DynamoDbAttribute("endereco_logradouro")
    public String getEnderecoLogradouro() {
        return enderecoLogradouro;
    }

    public void setEnderecoLogradouro(String enderecoLogradouro) {
        this.enderecoLogradouro = enderecoLogradouro;
    }

    @DynamoDbAttribute("endereco_bairro")
    public String getEnderecoBairro() {
        return enderecoBairro;
    }

    public void setEnderecoBairro(String enderecoBairro) {
        this.enderecoBairro = enderecoBairro;
    }

    @DynamoDbAttribute("endereco_cidade")
    public String getEnderecoCidade() {
        return enderecoCidade;
    }

    public void setEnderecoCidade(String enderecoCidade) {
        this.enderecoCidade = enderecoCidade;
    }

    @DynamoDbAttribute("endereco_codigo_postal")
    public String getEnderecoCodigoPostal() {
        return enderecoCodigoPostal;
    }

    public void setEnderecoCodigoPostal(String enderecoCodigoPostal) {
        this.enderecoCodigoPostal = enderecoCodigoPostal;
    }

    @DynamoDbAttribute("public_slug")
    public String getPublicSlug() {
        return publicSlug;
    }

    public void setPublicSlug(String publicSlug) {
        this.publicSlug = publicSlug;
    }
}
