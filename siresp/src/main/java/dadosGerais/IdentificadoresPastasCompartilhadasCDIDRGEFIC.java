package dadosGerais;

public enum IdentificadoresPastasCompartilhadasCDIDRGEFIC {

	REFERENCIA_PASTAS_MONITORAMENTO_GEFIC(1, "GEFIC"),
	
	TEXTO_IDENTIFICADOR_CIRURGIA_ELETIVA(0, "CIRURGIA ELETIVA"),
	TEXTO_IDENTIFICADOR_ELETIVAS(0, "ELETIVAS"),
	TEXTO_IDENTIFICADOR_OPM(0, "OPM"),
	
	MASCARA_ANO_DINAMICOS(12, "@@@@@@"),
	MASCARA_NOMES_DINAMICOS(12, "######"),
	
	TESTE_PASTA_RELATORIOS_GEFIC(9, "GEFIC"),
	TESTE_ARQUIVO_CONSOLIDADO_GEFIC_CIRURGIA_ELETIVA(9, TESTE_PASTA_RELATORIOS_GEFIC.getTextoIdentificador() + "\\Consolidado\\GEFIC " + MASCARA_NOMES_DINAMICOS.getTextoIdentificador() + ".xlsx"),
	TESTE_ARQUIVO_CONSOLIDADO_GEFIC_COPIA_CIRURGIA_ELETIVA(9, TESTE_PASTA_RELATORIOS_GEFIC.getTextoIdentificador() + "\\Consolidado\\Copia\\GEFIC " + MASCARA_NOMES_DINAMICOS.getTextoIdentificador() + ".xlsx"),
	TESTE_ARQUIVO_CONSOLIDADO_GEFIC_OPM(9, TESTE_PASTA_RELATORIOS_GEFIC.getTextoIdentificador() + "\\Consolidado\\GEFIC OPM " + MASCARA_NOMES_DINAMICOS.getTextoIdentificador() + ".xlsx"),
	TESTE_ARQUIVO_ENTIDADES(9,"GEFIC\\unidadesGEFIC.csv"),
	TESTE_ARQUIVO_STATUS_NORMALIZADO(9,"GEFIC\\StatusNormalizados.xlsx"),
	TESTE_ARQUIVO_COPIA_MONITORAMENTO_NAO_CONFORMIDADES(9, TESTE_PASTA_RELATORIOS_GEFIC.getTextoIdentificador() + "\\Consolidado\\MONITORAMENTO " + MASCARA_NOMES_DINAMICOS.getTextoIdentificador() + ".xlsx"),
	TESTE_ARQUIVO_MONITORAMENTO_NAO_CONFORMIDADES(9, TESTE_PASTA_RELATORIOS_GEFIC.getTextoIdentificador() + "\\Consolidado\\MONITORAMENTO " + MASCARA_NOMES_DINAMICOS.getTextoIdentificador() + ".xlsx"),
	TESTE_PASTA_ARQUIVOS_BAIXADOS(9, TESTE_PASTA_RELATORIOS_GEFIC.getTextoIdentificador() + "\\Baixados"),
	TESTE_PASTA_RELATORIOS_FECHAMENTO(9, TESTE_PASTA_RELATORIOS_GEFIC.getTextoIdentificador() + "\\Tabela 7\\Filas Nominais"),
	TESTE_ARQUIVO_CONSOLIDADO_GEFIC_CIRURGIA_ELETIVA_CDRL(9, TESTE_PASTA_RELATORIOS_GEFIC.getTextoIdentificador() + "\\Consolidado\\GEFIC " + MASCARA_NOMES_DINAMICOS.getTextoIdentificador() + ".xlsx"),
	TESTE_ARQUIVO_CONSOLIDADO_GEFIC_COPIA_CIRURGIA_ELETIVA_CDRL(9, TESTE_PASTA_RELATORIOS_GEFIC.getTextoIdentificador() + "\\Consolidado\\GEFIC " + MASCARA_NOMES_DINAMICOS.getTextoIdentificador() + ".xlsx"),
	TESTE_PASTA_AUTOMATIZACAO(0, "GEFIC\\Tabela 7"),
	TESTE_ARQUIVO_FILA_NOMINAL_VAZIO(12, "Fila Nominal GEFIC VAZIO.xlsx"),
	TESTE_ARQUIVO_PACIENTE_POR_ESPECIALIDADE_VAZIO(12, "Paciente por Especialidade GEFIC VAZIO.xlsx"),
	TESTE_ARQUIVO_TEMPO_DE_ESPERA_POR_PROCEDIMENTO(12, "Tempo de Espera por Procedimento GEFIC VAZIO.xlsx"),

	PROD_PASTA_RELATORIOS_GEFIC(9, "04. GEFIC"),
	PROD_ARQUIVO_CONSOLIDADO_GEFIC_CIRURGIA_ELETIVA(9, "02. LEITOS\\ADM_DERAC\\JANAINA\\GEFIC\\INDICADORES\\GEFIC " + MASCARA_NOMES_DINAMICOS.getTextoIdentificador() + ".xlsx"),
	PROD_ARQUIVO_CONSOLIDADO_GEFIC_COPIA_CIRURGIA_ELETIVA(9, PROD_PASTA_RELATORIOS_GEFIC.getTextoIdentificador() + "\\BANCO DE DADOS\\GEFIC " + MASCARA_NOMES_DINAMICOS.getTextoIdentificador() + ".xlsx"),
	PROD_ARQUIVO_CONSOLIDADO_GEFIC_OPM(9, PROD_PASTA_RELATORIOS_GEFIC.getTextoIdentificador() + "\\BANCO DE DADOS\\GEFIC OPM " + MASCARA_NOMES_DINAMICOS.getTextoIdentificador() + ".xlsx"),
	PROD_ARQUIVO_ENTIDADES(9, PROD_PASTA_RELATORIOS_GEFIC.getTextoIdentificador() + "\\BANCO DE DADOS\\Base para automatização\\GEFIC\\unidadesGEFIC.csv"),
	PROD_ARQUIVO_STATUS_NORMALIZADO(9,PROD_PASTA_RELATORIOS_GEFIC.getTextoIdentificador() + "\\BANCO DE DADOS\\Base para automatização\\GEFIC\\StatusNormalizados.xlsx"),
	PROD_ARQUIVO_MONITORAMENTO_NAO_CONFORMIDADES(9, "02. LEITOS\\ADM_DERAC\\JANAINA\\MONITORAMENTOS " + MASCARA_ANO_DINAMICOS.getTextoIdentificador() + "\\MONITORAMENTO " + MASCARA_NOMES_DINAMICOS.getTextoIdentificador() + ".xlsx"),
	PROD_ARQUIVO_COPIA_MONITORAMENTO_NAO_CONFORMIDADES(9, PROD_PASTA_RELATORIOS_GEFIC.getTextoIdentificador() + "\\BANCO DE DADOS\\MONITORAMENTO " + MASCARA_NOMES_DINAMICOS.getTextoIdentificador() + ".xlsx"),
	PROD_PASTA_ARQUIVOS_BAIXADOS(9, "\\FILAS QUANTITATIVAS - DADOS BAIXADOS - NÃO ALTERAR"),
	PROD_PASTA_RELATORIOS_FECHAMENTO(9, "\\TABELAS RELATÓRIOS - FILAS"),
	PROD_ARQUIVO_CONSOLIDADO_GEFIC_CIRURGIA_ELETIVA_CDRL(9, PROD_PASTA_RELATORIOS_GEFIC.getTextoIdentificador() + "\\BANCO DE DADOS\\GEFIC\\GEFIC " + MASCARA_NOMES_DINAMICOS.getTextoIdentificador() + ".xlsx"),
	PROD_ARQUIVO_CONSOLIDADO_GEFIC_COPIA_CIRURGIA_ELETIVA_CDRL(9, "02. LEITOS\\ADM_DERAC\\JANAINA\\GEFIC\\INDICADORES\\GEFIC " + MASCARA_NOMES_DINAMICOS.getTextoIdentificador() + ".xlsx"),
	PROD_PASTA_AUTOMATIZACAO(0, "BANCO DE DADOS\\Base para automatização"),
	PROD_ARQUIVO_FILA_NOMINAL_VAZIO(12, "Fila Nominal GEFIC VAZIO.xlsx"),
	PROD_ARQUIVO_PACIENTE_POR_ESPECIALIDADE_VAZIO(12, "Paciente por Especialidade GEFIC VAZIO.xlsx"),
	PROD_ARQUIVO_TEMPO_DE_ESPERA_POR_PROCEDIMENTO(12, "Tempo de Espera por Procedimento GEFIC VAZIO.xlsx"),

	TESTE(TESTE_PASTA_RELATORIOS_GEFIC.getTextoIdentificador(), TESTE_ARQUIVO_ENTIDADES.getTextoIdentificador(), 
			TESTE_ARQUIVO_CONSOLIDADO_GEFIC_CIRURGIA_ELETIVA.getTextoIdentificador(), TESTE_ARQUIVO_CONSOLIDADO_GEFIC_OPM.getTextoIdentificador(),
			TESTE_ARQUIVO_STATUS_NORMALIZADO.getTextoIdentificador(), TESTE_ARQUIVO_MONITORAMENTO_NAO_CONFORMIDADES.getTextoIdentificador(),
			TESTE_PASTA_ARQUIVOS_BAIXADOS.getTextoIdentificador(), TESTE_PASTA_RELATORIOS_FECHAMENTO.getTextoIdentificador(), 
			TESTE_ARQUIVO_CONSOLIDADO_GEFIC_CIRURGIA_ELETIVA_CDRL.getTextoIdentificador(), TESTE_PASTA_AUTOMATIZACAO.getTextoIdentificador(), 
			TESTE_ARQUIVO_FILA_NOMINAL_VAZIO.getTextoIdentificador(), TESTE_ARQUIVO_CONSOLIDADO_GEFIC_COPIA_CIRURGIA_ELETIVA.getTextoIdentificador(),
			TESTE_ARQUIVO_CONSOLIDADO_GEFIC_COPIA_CIRURGIA_ELETIVA_CDRL.getTextoIdentificador(), TESTE_ARQUIVO_COPIA_MONITORAMENTO_NAO_CONFORMIDADES.getTextoIdentificador(),
			TESTE_ARQUIVO_PACIENTE_POR_ESPECIALIDADE_VAZIO.getTextoIdentificador(), TESTE_ARQUIVO_TEMPO_DE_ESPERA_POR_PROCEDIMENTO.getTextoIdentificador()),
	
	PRODUCAO(PROD_PASTA_RELATORIOS_GEFIC.getTextoIdentificador(), PROD_ARQUIVO_ENTIDADES.getTextoIdentificador(), 
			PROD_ARQUIVO_CONSOLIDADO_GEFIC_CIRURGIA_ELETIVA.getTextoIdentificador(), PROD_ARQUIVO_CONSOLIDADO_GEFIC_OPM.getTextoIdentificador(), 
			PROD_ARQUIVO_STATUS_NORMALIZADO.getTextoIdentificador(), PROD_ARQUIVO_MONITORAMENTO_NAO_CONFORMIDADES.getTextoIdentificador(),
			PROD_PASTA_ARQUIVOS_BAIXADOS.getTextoIdentificador(), PROD_PASTA_RELATORIOS_FECHAMENTO.getTextoIdentificador(),
			PROD_ARQUIVO_CONSOLIDADO_GEFIC_CIRURGIA_ELETIVA_CDRL.getTextoIdentificador(), PROD_PASTA_AUTOMATIZACAO.getTextoIdentificador(), 
			PROD_ARQUIVO_FILA_NOMINAL_VAZIO.getTextoIdentificador(), PROD_ARQUIVO_CONSOLIDADO_GEFIC_COPIA_CIRURGIA_ELETIVA.getTextoIdentificador(),
			PROD_ARQUIVO_CONSOLIDADO_GEFIC_COPIA_CIRURGIA_ELETIVA_CDRL.getTextoIdentificador(), PROD_ARQUIVO_COPIA_MONITORAMENTO_NAO_CONFORMIDADES.getTextoIdentificador(),
			PROD_ARQUIVO_PACIENTE_POR_ESPECIALIDADE_VAZIO.getTextoIdentificador(), PROD_ARQUIVO_TEMPO_DE_ESPERA_POR_PROCEDIMENTO.getTextoIdentificador());
	
	private String pastaDadosGEFIC;
	private String arquivoConsolidadoGEFICCirurgiasEletivas;
	private String arquivoConsolidadoGEFICOPM;
	private String arquivoEntidades;
	private String arquivoStatusNormalizados;
	private String arquivoMonitoramentoNaoConformidades;
	private String pastaArquivosBaixados;
	private String relatoriosFechamento;
	private String arquivoConsolidadoGEFICCirurgiasEletivasCDRL;
	private String arquivoFilaNominalVazio;
	private String pastaAutomatizacao;
	private String copiaArquivoConsolidadoGEFICCirurgiasEletivas;
	private String copiaArquivoConsolidadoGEFICCirurgiasEletivasCDRL;
	private String copiaArquivoMonitoramentoNaoConformidades;
	private String arquivoPacientePorEspecialidadeVazio;
	private String arquivoTempoDeEsperaPorProcedimentoVazio;
	
	private int indice;
	private String textoIdentificador;
	
	IdentificadoresPastasCompartilhadasCDIDRGEFIC(int indice, String textoIdentificador)
	{
		this.setIndice(indice);
		this.textoIdentificador = textoIdentificador;
	}
	
	IdentificadoresPastasCompartilhadasCDIDRGEFIC(String pastaDadosGEFIC, String arquivoEntidades, String arquivoConsolidadoGEFICCirurgiasEletivas, 
			String arquivoConsolidadoGEFICOPM, String arquivoStatusNormalizados, String arquivoMonitoramentoNaoConformidades, String pastaArquivosBaixados, 
			String relatoriosFechamento, String arquivoConsolidadoGEFICCirurgiasEletivasCDRL, String pastaAutomatizacao, String arquivoFilaNominalVazio,
			String copiaArquivoConsolidadoGEFICCirurgiasEletivas, String copiaArquivoConsolidadoGEFICCirurgiasEletivasCDRL, String copiaArquivoMonitoramentoNaoConformidades,
			String arquivoPacientePorEspecialidadeVazio, String arquivoTempoDeEsperaPorProcedimentoVazio)
	{
		this.pastaDadosGEFIC = pastaDadosGEFIC;
		this.arquivoConsolidadoGEFICCirurgiasEletivas = arquivoConsolidadoGEFICCirurgiasEletivas;
		this.arquivoEntidades = arquivoEntidades;
		this.arquivoConsolidadoGEFICOPM = arquivoConsolidadoGEFICOPM;
		this.arquivoStatusNormalizados = arquivoStatusNormalizados;
		this.arquivoMonitoramentoNaoConformidades = arquivoMonitoramentoNaoConformidades;
		this.pastaArquivosBaixados = pastaArquivosBaixados;
		this.relatoriosFechamento = relatoriosFechamento;
		this.arquivoConsolidadoGEFICCirurgiasEletivasCDRL = arquivoConsolidadoGEFICCirurgiasEletivasCDRL;
		this.arquivoFilaNominalVazio = arquivoFilaNominalVazio;
		this.pastaAutomatizacao = pastaAutomatizacao;
		this.copiaArquivoConsolidadoGEFICCirurgiasEletivas = copiaArquivoConsolidadoGEFICCirurgiasEletivas;
		this.copiaArquivoConsolidadoGEFICCirurgiasEletivasCDRL = copiaArquivoConsolidadoGEFICCirurgiasEletivasCDRL;
		this.copiaArquivoMonitoramentoNaoConformidades = copiaArquivoMonitoramentoNaoConformidades;
		this.arquivoPacientePorEspecialidadeVazio = arquivoPacientePorEspecialidadeVazio;
		this.arquivoTempoDeEsperaPorProcedimentoVazio = arquivoTempoDeEsperaPorProcedimentoVazio;
	}

	public String getTextoIdentificador() {
		return textoIdentificador;
	}

	public void setTextoIdentificador(String textoIdentificador) {
		this.textoIdentificador = textoIdentificador;
	}

	public int getIndice() {
		return indice;
	}

	public void setIndice(int indice) {
		this.indice = indice;
	}

	public String getPastaDadosGEFIC() {
		return pastaDadosGEFIC;
	}

	public void setPastaDadosGEFIC(String pastaDadosGEFIC) {
		this.pastaDadosGEFIC = pastaDadosGEFIC;
	}

	public String getArquivoConsolidadoGEFICCirurgiasEletivas() {
		return arquivoConsolidadoGEFICCirurgiasEletivas;
	}

	public void setArquivoConsolidadoGEFICCirurgiasEletivas(String arquivoConsolidadoGEFICCirurgiasEletivas) {
		this.arquivoConsolidadoGEFICCirurgiasEletivas = arquivoConsolidadoGEFICCirurgiasEletivas;
	}

	public String getArquivoEntidades() {
		return arquivoEntidades;
	}

	public void setArquivoEntidades(String arquivoEntidades) {
		this.arquivoEntidades = arquivoEntidades;
	}

	public String getArquivoConsolidadoGEFICOPM() {
		return arquivoConsolidadoGEFICOPM;
	}

	public void setArquivoConsolidadoGEFICOPM(String arquivoConsolidadoGEFICOPM) {
		this.arquivoConsolidadoGEFICOPM = arquivoConsolidadoGEFICOPM;
	}

	public String getArquivoStatusNormalizados() {
		return arquivoStatusNormalizados;
	}

	public void setArquivoStatusNormalizados(String arquivoStatusNormalizados) {
		this.arquivoStatusNormalizados = arquivoStatusNormalizados;
	}

	public String getArquivoMonitoramentoNaoConformidades() {
		return arquivoMonitoramentoNaoConformidades;
	}

	public void setArquivoMonitoramentoNaoConformidades(String arquivoMonitoramentoNaoConformidades) {
		this.arquivoMonitoramentoNaoConformidades = arquivoMonitoramentoNaoConformidades;
	}

	public String getPastaArquivosBaixados() {
		return pastaArquivosBaixados;
	}

	public void setPastaArquivosBaixados(String pastaArquivosBaixados) {
		this.pastaArquivosBaixados = pastaArquivosBaixados;
	}

	public String getRelatoriosFechamento() {
		return relatoriosFechamento;
	}

	public void setRelatoriosFechamento(String relatoriosFechamento) {
		this.relatoriosFechamento = relatoriosFechamento;
	}

	public String getArquivoConsolidadoGEFICCirurgiasEletivasCDRL() {
		return arquivoConsolidadoGEFICCirurgiasEletivasCDRL;
	}

	public void setArquivoConsolidadoGEFICCirurgiasEletivasCDRL(String arquivoConsolidadoGEFICCirurgiasEletivasCDRL) {
		this.arquivoConsolidadoGEFICCirurgiasEletivasCDRL = arquivoConsolidadoGEFICCirurgiasEletivasCDRL;
	}

	public String getArquivoFilaNominalVazio() {
		return arquivoFilaNominalVazio;
	}

	public void setArquivoFilaNominalVazio(String arquivoFilaNominalVazio) {
		this.arquivoFilaNominalVazio = arquivoFilaNominalVazio;
	}

	public String getPastaAutomatizacao() {
		return pastaAutomatizacao;
	}

	public void setPastaAutomatizacao(String pastaAutomatizacao) {
		this.pastaAutomatizacao = pastaAutomatizacao;
	}

	public String getCopiaArquivoConsolidadoGEFICCirurgiasEletivas() {
		return copiaArquivoConsolidadoGEFICCirurgiasEletivas;
	}

	public void setCopiaArquivoConsolidadoGEFICCirurgiasEletivas(
			String copiaArquivoConsolidadoGEFICCirurgiasEletivas) {
		this.copiaArquivoConsolidadoGEFICCirurgiasEletivas = copiaArquivoConsolidadoGEFICCirurgiasEletivas;
	}

	public String getCopiaArquivoConsolidadoGEFICCirurgiasEletivasCDRL() {
		return copiaArquivoConsolidadoGEFICCirurgiasEletivasCDRL;
	}

	public void setCopiaArquivoConsolidadoGEFICCirurgiasEletivasCDRL(
			String copiaArquivoConsolidadoGEFICCirurgiasEletivasCDRL) {
		this.copiaArquivoConsolidadoGEFICCirurgiasEletivasCDRL = copiaArquivoConsolidadoGEFICCirurgiasEletivasCDRL;
	}

	public String getCopiaArquivoMonitoramentoNaoConformidades() {
		return copiaArquivoMonitoramentoNaoConformidades;
	}

	public void setCopiaArquivoMonitoramentoNaoConformidades(String copiaArquivoMonitoramentoNaoConformidades) {
		this.copiaArquivoMonitoramentoNaoConformidades = copiaArquivoMonitoramentoNaoConformidades;
	}

	public String getArquivoPacientePorEspecialidadeVazio() {
		return arquivoPacientePorEspecialidadeVazio;
	}

	public void setArquivoPacientePorEspecialidadeVazio(String arquivoPacientePorEspecialidadeVazio) {
		this.arquivoPacientePorEspecialidadeVazio = arquivoPacientePorEspecialidadeVazio;
	}

	public String getArquivoTempoDeEsperaPorProcedimentoVazio() {
		return arquivoTempoDeEsperaPorProcedimentoVazio;
	}

	public void setArquivoTempoDeEsperaPorProcedimentoVazio(String arquivoTempoDeEsperaPorProcedimentoVazio) {
		this.arquivoTempoDeEsperaPorProcedimentoVazio = arquivoTempoDeEsperaPorProcedimentoVazio;
	}
}
