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
	TESTE_PASTA_CONSOLIDADO_GEFIC_CIRURGIA_ELETIVA(9, TESTE_PASTA_RELATORIOS_GEFIC.getTextoIdentificador() + "\\Consolidado"),
	TESTE_PASTA_CONSOLIDADO_GEFIC_COPIA_CIRURGIA_ELETIVA(9, TESTE_PASTA_RELATORIOS_GEFIC.getTextoIdentificador() + "\\Consolidado\\Copia"),
	TESTE_NOME_ARQUIVO_GEFIC_REALIZADOS(9, "Realizados.xlsx"),
	TESTE_NOME_ARQUIVO_PACIENTES_POR_ESPECIALIDADE(9, "Pacientes por Especialidade.xlsx"),
	TESTE_NOME_ARQUIVO_TEMPOS_DE_ESPERA_POR_PROCEDIMENTO(9, "Tempos de Espera por Procedimento.xlsx"),
	TESTE_NOME_ARQUIVO_ANALISE_TEMPOS_DE_ESPERA_POR_PROCEDIMENTO(9, "Análise Tempos de Espera por Procedimento.xlsx"),
	TESTE_ARQUIVO_ANALISE_TEMPO_DE_ESPERA_POR_PROCEDIMENTO_VAZIO(12, "Análise Tempo de Espera por Procedimento GEFIC VAZIO.xlsx"),
	TESTE_PASTA_DEMANDA_REPRIMIDA(12, "GEFIC\\Demanda Reprimida"),
	TESTE_ARQUIVO_DEMANDA_REPRIMIDA_VAZIO(12, "Demanda Reprimida - VAZIO.xlsx"),
	TESTE_ARQUIVO_FILA_VAZIO(12, "GEFIC - FILA - VAZIO.xlsx"),
	TESTE_ARQUIVO_BAIXADO_PACIENTES_POR_ESPECIALIDADE_VAZIO(13, "GEFIC - PACIENTE POR ESPECIALIDADE - VAZIO.xlsx"),
	TESTE_ARQUIVO_BAIXADO_TEMPO_DE_ESPERA_POR_PROCEDIMENTO_VAZIO(14, "GEFIC - TEMPO DE ESPERA POR PROCEDIMENTO - VAZIO.xlsx"),
	TESTE_ARQUIVO_TRANSFERENCIAS_VAZIO(12, "Transferências - VAZIO.xlsx"),
	TESTE_ARQUIVO_SAIDAS_BAIXADO_VAZIO(12, "GEFIC - SAIDAS - VAZIO.xlsx"),
	TESTE_ARQUIVO_SAIDAS_VAZIO(12, "Saídas - VAZIO.xlsx"),
	TESTE_ARQUIVO_ENTRADAS_BAIXADO_VAZIO(12, "GEFIC - ENTRADAS - VAZIO.xlsx"),
	TESTE_ARQUIVO_ENTRADAS_VAZIO(12, "Entradas - VAZIO.xlsx"),

	PROD_PASTA_RELATORIOS_GEFIC(9, "04. GEFIC"),
	PROD_ARQUIVO_CONSOLIDADO_GEFIC_CIRURGIA_ELETIVA(9, "02. LEITOS\\ADM_DERAC\\JANAINA\\GEFIC\\INDICADORES\\GEFIC " + MASCARA_NOMES_DINAMICOS.getTextoIdentificador() + ".xlsx"),
	PROD_ARQUIVO_CONSOLIDADO_GEFIC_COPIA_CIRURGIA_ELETIVA(9, PROD_PASTA_RELATORIOS_GEFIC.getTextoIdentificador() + "\\BANCO DE DADOS\\GEFIC " + MASCARA_NOMES_DINAMICOS.getTextoIdentificador() + ".xlsx"),
	PROD_ARQUIVO_CONSOLIDADO_GEFIC_OPM(9, PROD_PASTA_RELATORIOS_GEFIC.getTextoIdentificador() + "\\BANCO DE DADOS\\GEFIC OPM " + MASCARA_NOMES_DINAMICOS.getTextoIdentificador() + ".xlsx"),
	PROD_ARQUIVO_ENTIDADES(9, "\\BANCO DE DADOS\\Base para automatização\\GEFIC\\unidadesGEFIC.csv"),
	PROD_ARQUIVO_STATUS_NORMALIZADO(9, "\\BANCO DE DADOS\\Base para automatização\\GEFIC\\StatusNormalizados.xlsx"),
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
	PROD_PASTA_CONSOLIDADO_GEFIC_CIRURGIA_ELETIVA(9, "02. LEITOS\\ADM_DERAC\\JANAINA\\GEFIC\\INDICADORES"),
	PROD_PASTA_CONSOLIDADO_GEFIC_COPIA_CIRURGIA_ELETIVA(9, PROD_PASTA_RELATORIOS_GEFIC.getTextoIdentificador() + "\\BANCO DE DADOS"),
	PROD_NOME_ARQUIVO_GEFIC_REALIZADOS(9, "Realizados.xlsx"),
	PROD_NOME_ARQUIVO_PACIENTES_POR_ESPECIALIDADE(9, "Pacientes por Especialidade.xlsx"),
	PROD_NOME_ARQUIVO_TEMPOS_DE_ESPERA_POR_PROCEDIMENTO(9, "Tempos de Espera por Procedimento.xlsx"),
	PROD_NOME_ARQUIVO_ANALISE_TEMPOS_DE_ESPERA_POR_PROCEDIMENTO(9, "Análise Tempos de Espera por Procedimento.xlsx"),
	PROD_ARQUIVO_ANALISE_TEMPO_DE_ESPERA_POR_PROCEDIMENTO_VAZIO(12, "Análise Tempo de Espera por Procedimento GEFIC VAZIO.xlsx"),
	PROD_PASTA_DEMANDA_REPRIMIDA(12, "\\DEMANDA REPRIMIDA"),
	PROD_ARQUIVO_DEMANDA_REPRIMIDA_VAZIO(12, "Demanda Reprimida - VAZIO.xlsx"),
	PROD_ARQUIVO_FILA_VAZIO(12, "GEFIC - FILA - VAZIO.xlsx"),
	PROD_ARQUIVO_BAIXADO_PACIENTES_POR_ESPECIALIDADE_VAZIO(13, "GEFIC - PACIENTE POR ESPECIALIDADE - VAZIO.xlsx"),
	PROD_ARQUIVO_BAIXADO_TEMPO_DE_ESPERA_POR_PROCEDIMENTO_VAZIO(14, "GEFIC - TEMPO DE ESPERA POR PROCEDIMENTO - VAZIO.xlsx"),
	PROD_ARQUIVO_TRANSFERENCIAS_VAZIO(12, "Transferências - VAZIO.xlsx"),
	PROD_ARQUIVO_SAIDAS_BAIXADO_VAZIO(12, "GEFIC - SAIDAS - VAZIO.xlsx"),
	PROD_ARQUIVO_SAIDAS_VAZIO(12, "Saídas - VAZIO.xlsx"),
	PROD_ARQUIVO_ENTRADAS_BAIXADO_VAZIO(12, "GEFIC - ENTRADAS - VAZIO.xlsx"),
	PROD_ARQUIVO_ENTRADAS_VAZIO(12, "Entradas - VAZIO.xlsx"),

	TESTE(TESTE_PASTA_RELATORIOS_GEFIC.getTextoIdentificador(), TESTE_ARQUIVO_ENTIDADES.getTextoIdentificador(), 
			TESTE_ARQUIVO_CONSOLIDADO_GEFIC_CIRURGIA_ELETIVA.getTextoIdentificador(), TESTE_ARQUIVO_CONSOLIDADO_GEFIC_OPM.getTextoIdentificador(),
			TESTE_ARQUIVO_STATUS_NORMALIZADO.getTextoIdentificador(), TESTE_ARQUIVO_MONITORAMENTO_NAO_CONFORMIDADES.getTextoIdentificador(),
			TESTE_PASTA_ARQUIVOS_BAIXADOS.getTextoIdentificador(), TESTE_PASTA_RELATORIOS_FECHAMENTO.getTextoIdentificador(), 
			TESTE_ARQUIVO_CONSOLIDADO_GEFIC_CIRURGIA_ELETIVA_CDRL.getTextoIdentificador(), TESTE_PASTA_AUTOMATIZACAO.getTextoIdentificador(), 
			TESTE_ARQUIVO_FILA_NOMINAL_VAZIO.getTextoIdentificador(), TESTE_ARQUIVO_CONSOLIDADO_GEFIC_COPIA_CIRURGIA_ELETIVA.getTextoIdentificador(),
			TESTE_ARQUIVO_CONSOLIDADO_GEFIC_COPIA_CIRURGIA_ELETIVA_CDRL.getTextoIdentificador(), TESTE_ARQUIVO_COPIA_MONITORAMENTO_NAO_CONFORMIDADES.getTextoIdentificador(),
			TESTE_ARQUIVO_PACIENTE_POR_ESPECIALIDADE_VAZIO.getTextoIdentificador(), TESTE_ARQUIVO_TEMPO_DE_ESPERA_POR_PROCEDIMENTO.getTextoIdentificador(),
			TESTE_PASTA_CONSOLIDADO_GEFIC_CIRURGIA_ELETIVA.getTextoIdentificador(), TESTE_PASTA_CONSOLIDADO_GEFIC_COPIA_CIRURGIA_ELETIVA.getTextoIdentificador(),
			TESTE_NOME_ARQUIVO_GEFIC_REALIZADOS.getTextoIdentificador(), TESTE_NOME_ARQUIVO_PACIENTES_POR_ESPECIALIDADE.getTextoIdentificador(),
			TESTE_NOME_ARQUIVO_TEMPOS_DE_ESPERA_POR_PROCEDIMENTO.getTextoIdentificador(), TESTE_NOME_ARQUIVO_ANALISE_TEMPOS_DE_ESPERA_POR_PROCEDIMENTO.getTextoIdentificador(),
			TESTE_ARQUIVO_ANALISE_TEMPO_DE_ESPERA_POR_PROCEDIMENTO_VAZIO.getTextoIdentificador(), TESTE_PASTA_DEMANDA_REPRIMIDA.getTextoIdentificador(),
			TESTE_ARQUIVO_DEMANDA_REPRIMIDA_VAZIO.getTextoIdentificador(), TESTE_ARQUIVO_FILA_VAZIO.getTextoIdentificador(),
			TESTE_ARQUIVO_BAIXADO_PACIENTES_POR_ESPECIALIDADE_VAZIO.getTextoIdentificador(), TESTE_ARQUIVO_BAIXADO_TEMPO_DE_ESPERA_POR_PROCEDIMENTO_VAZIO.getTextoIdentificador(),
			TESTE_ARQUIVO_TRANSFERENCIAS_VAZIO.getTextoIdentificador(), TESTE_ARQUIVO_SAIDAS_BAIXADO_VAZIO.getTextoIdentificador(), TESTE_ARQUIVO_SAIDAS_VAZIO.getTextoIdentificador(),
			TESTE_ARQUIVO_ENTRADAS_BAIXADO_VAZIO.getTextoIdentificador(), TESTE_ARQUIVO_ENTRADAS_VAZIO.getTextoIdentificador()),
	
	PRODUCAO(PROD_PASTA_RELATORIOS_GEFIC.getTextoIdentificador(), PROD_ARQUIVO_ENTIDADES.getTextoIdentificador(), 
			PROD_ARQUIVO_CONSOLIDADO_GEFIC_CIRURGIA_ELETIVA.getTextoIdentificador(), PROD_ARQUIVO_CONSOLIDADO_GEFIC_OPM.getTextoIdentificador(), 
			PROD_ARQUIVO_STATUS_NORMALIZADO.getTextoIdentificador(), PROD_ARQUIVO_MONITORAMENTO_NAO_CONFORMIDADES.getTextoIdentificador(),
			PROD_PASTA_ARQUIVOS_BAIXADOS.getTextoIdentificador(), PROD_PASTA_RELATORIOS_FECHAMENTO.getTextoIdentificador(),
			PROD_ARQUIVO_CONSOLIDADO_GEFIC_CIRURGIA_ELETIVA_CDRL.getTextoIdentificador(), PROD_PASTA_AUTOMATIZACAO.getTextoIdentificador(), 
			PROD_ARQUIVO_FILA_NOMINAL_VAZIO.getTextoIdentificador(), PROD_ARQUIVO_CONSOLIDADO_GEFIC_COPIA_CIRURGIA_ELETIVA.getTextoIdentificador(),
			PROD_ARQUIVO_CONSOLIDADO_GEFIC_COPIA_CIRURGIA_ELETIVA_CDRL.getTextoIdentificador(), PROD_ARQUIVO_COPIA_MONITORAMENTO_NAO_CONFORMIDADES.getTextoIdentificador(),
			PROD_ARQUIVO_PACIENTE_POR_ESPECIALIDADE_VAZIO.getTextoIdentificador(), PROD_ARQUIVO_TEMPO_DE_ESPERA_POR_PROCEDIMENTO.getTextoIdentificador(), 
			PROD_PASTA_CONSOLIDADO_GEFIC_CIRURGIA_ELETIVA.getTextoIdentificador(), PROD_PASTA_CONSOLIDADO_GEFIC_COPIA_CIRURGIA_ELETIVA.getTextoIdentificador(),
			PROD_NOME_ARQUIVO_GEFIC_REALIZADOS.getTextoIdentificador(), PROD_NOME_ARQUIVO_PACIENTES_POR_ESPECIALIDADE.getTextoIdentificador(),
			PROD_NOME_ARQUIVO_TEMPOS_DE_ESPERA_POR_PROCEDIMENTO.getTextoIdentificador(), PROD_NOME_ARQUIVO_ANALISE_TEMPOS_DE_ESPERA_POR_PROCEDIMENTO.getTextoIdentificador(),
			PROD_ARQUIVO_ANALISE_TEMPO_DE_ESPERA_POR_PROCEDIMENTO_VAZIO.getTextoIdentificador(), PROD_PASTA_DEMANDA_REPRIMIDA.getTextoIdentificador(),
			PROD_ARQUIVO_DEMANDA_REPRIMIDA_VAZIO.getTextoIdentificador(), PROD_ARQUIVO_FILA_VAZIO.getTextoIdentificador(),
			PROD_ARQUIVO_BAIXADO_PACIENTES_POR_ESPECIALIDADE_VAZIO.getTextoIdentificador(), PROD_ARQUIVO_BAIXADO_TEMPO_DE_ESPERA_POR_PROCEDIMENTO_VAZIO.getTextoIdentificador(),
			PROD_ARQUIVO_TRANSFERENCIAS_VAZIO.getTextoIdentificador(), PROD_ARQUIVO_SAIDAS_BAIXADO_VAZIO.getTextoIdentificador(), PROD_ARQUIVO_SAIDAS_VAZIO.getTextoIdentificador(),
			PROD_ARQUIVO_ENTRADAS_BAIXADO_VAZIO.getTextoIdentificador(), PROD_ARQUIVO_ENTRADAS_VAZIO.getTextoIdentificador());
	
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
	private String pastaConsolidadoGEFICCirurgiasEletivas;
	private String pastaConsolidadoGEFICCopiaCirurgiasEletivas;
	private String nomeArquivoGEFICRealizados;
	private String nomeArquivoPacientesPorEspecialidade;
	private String nomeArquivoTemposDeEsperaPorProcedimento;
	private String nomeArquivoAnaliseTemposDeEsperaPorProcedimentoString;
	private String arquivoAnaliseTempoDeEsperaPorProcedimentoVazio;
	private String pastaDemandaReprimida;
	private String arquivoDemandaReprimidaVazio;
	private String arquivoFilaVazio;
	private String arquivoBaixadoPacientePorEspecialidadeVazio;
	private String arquivoBaixadoTempoDeEsperaPorProcedimentoVazio;
	private String arquivoTransferenciasVazio;
	private String arquivoSaidasBaixadoVazio;
	private String arquivoSaidasVazio;
	private String arquivoEntradasBaixadoVazio;
	private String arquivoEntradasVazio;
	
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
			String arquivoPacientePorEspecialidadeVazio, String arquivoTempoDeEsperaPorProcedimentoVazio, String pastaConsolidadoGEFICCirurgiasEletivas, 
			String pastaConsolidadoGEFICCopiaCirurgiasEletivas, String nomeArquivoGEFICRealizados, String nomeArquivoPacientesPorEspecialidade, 
			String nomeArquivoTemposDeEsperaPorProcedimento, String nomeArquivoAnaliseTemposDeEsperaPorProcedimentoString, String arquivoAnaliseTempoDeEsperaPorProcedimentoVazio,
			String pastaDemandaReprimida, String arquivoDemandaReprimidaVazio, String arquivoFilaVazio, String arquivoBaixadoPacientePorEspecialidadeVazio, 
			String arquivoBaixadoTempoDeEsperaPorProcedimentoVazio, String arquivoTransferenciasVazio, String arquivoSaidasBaixadoVazio, String arquivoSaidasVazio,
			String arquivoEntradasBaixadoVazio, String arquivoEntradasVazio)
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
		this.pastaConsolidadoGEFICCirurgiasEletivas = pastaConsolidadoGEFICCirurgiasEletivas;
		this.pastaConsolidadoGEFICCopiaCirurgiasEletivas = pastaConsolidadoGEFICCopiaCirurgiasEletivas;
		this.setNomeArquivoGEFICRealizados(nomeArquivoGEFICRealizados);
		this.setNomeArquivoPacientesPorEspecialidade(nomeArquivoPacientesPorEspecialidade);
		this.setNomeArquivoTemposDeEsperaPorProcedimento(nomeArquivoTemposDeEsperaPorProcedimento);
		this.setNomeArquivoAnaliseTemposDeEsperaPorProcedimentoString(nomeArquivoAnaliseTemposDeEsperaPorProcedimentoString);
		this.arquivoAnaliseTempoDeEsperaPorProcedimentoVazio = arquivoAnaliseTempoDeEsperaPorProcedimentoVazio;
		this.pastaDemandaReprimida = pastaDemandaReprimida;
		this.arquivoDemandaReprimidaVazio = arquivoDemandaReprimidaVazio;
		this.arquivoFilaVazio = arquivoFilaVazio;
		this.arquivoBaixadoPacientePorEspecialidadeVazio = arquivoBaixadoPacientePorEspecialidadeVazio;
		this.arquivoBaixadoTempoDeEsperaPorProcedimentoVazio = arquivoBaixadoTempoDeEsperaPorProcedimentoVazio;
		this.arquivoTransferenciasVazio = arquivoTransferenciasVazio;
		this.arquivoSaidasBaixadoVazio = arquivoSaidasBaixadoVazio;
		this.arquivoSaidasVazio = arquivoSaidasVazio;
		this.arquivoEntradasBaixadoVazio = arquivoEntradasBaixadoVazio;
		this.arquivoEntradasVazio = arquivoEntradasVazio;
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

	public String getPastaConsolidadoGEFICCirurgiasEletivas() {
		return pastaConsolidadoGEFICCirurgiasEletivas;
	}

	public void setPastaConsolidadoGEFICCirurgiasEletivas(String pastaConsolidadoGEFICCirurgiasEletivas) {
		this.pastaConsolidadoGEFICCirurgiasEletivas = pastaConsolidadoGEFICCirurgiasEletivas;
	}

	public String getPastaConsolidadoGEFICCopiaCirurgiasEletivas() {
		return pastaConsolidadoGEFICCopiaCirurgiasEletivas;
	}

	public void setPastaConsolidadoGEFICCopiaCirurgiasEletivas(String pastaConsolidadoGEFICCopiaCirurgiasEletivas) {
		this.pastaConsolidadoGEFICCopiaCirurgiasEletivas = pastaConsolidadoGEFICCopiaCirurgiasEletivas;
	}

	public String getNomeArquivoGEFICRealizados() {
		return nomeArquivoGEFICRealizados;
	}

	public void setNomeArquivoGEFICRealizados(String nomeArquivoGEFICRealizados) {
		this.nomeArquivoGEFICRealizados = nomeArquivoGEFICRealizados;
	}

	public String getNomeArquivoPacientesPorEspecialidade() {
		return nomeArquivoPacientesPorEspecialidade;
	}

	public void setNomeArquivoPacientesPorEspecialidade(String nomeArquivoPacientesPorEspecialidade) {
		this.nomeArquivoPacientesPorEspecialidade = nomeArquivoPacientesPorEspecialidade;
	}

	public String getNomeArquivoTemposDeEsperaPorProcedimento() {
		return nomeArquivoTemposDeEsperaPorProcedimento;
	}

	public void setNomeArquivoTemposDeEsperaPorProcedimento(String nomeArquivoTemposDeEsperaPorProcedimento) {
		this.nomeArquivoTemposDeEsperaPorProcedimento = nomeArquivoTemposDeEsperaPorProcedimento;
	}

	public String getNomeArquivoAnaliseTemposDeEsperaPorProcedimentoString() {
		return nomeArquivoAnaliseTemposDeEsperaPorProcedimentoString;
	}

	public void setNomeArquivoAnaliseTemposDeEsperaPorProcedimentoString(
			String nomeArquivoAnaliseTemposDeEsperaPorProcedimentoString) {
		this.nomeArquivoAnaliseTemposDeEsperaPorProcedimentoString = nomeArquivoAnaliseTemposDeEsperaPorProcedimentoString;
	}

	public String getArquivoAnaliseTempoDeEsperaPorProcedimentoVazio() {
		return arquivoAnaliseTempoDeEsperaPorProcedimentoVazio;
	}

	public void setArquivoAnaliseTempoDeEsperaPorProcedimentoVazio(
			String arquivoAnaliseTempoDeEsperaPorProcedimentoVazio) {
		this.arquivoAnaliseTempoDeEsperaPorProcedimentoVazio = arquivoAnaliseTempoDeEsperaPorProcedimentoVazio;
	}

	public String getPastaDemandaReprimida() {
		return pastaDemandaReprimida;
	}

	public void setPastaDemandaReprimida(String pastaDemandaReprimida) {
		this.pastaDemandaReprimida = pastaDemandaReprimida;
	}

	public String getArquivoDemandaReprimidaVazio() {
		return arquivoDemandaReprimidaVazio;
	}

	public void setArquivoDemandaReprimidaVazio(String arquivoDemandaReprimidaVazio) {
		this.arquivoDemandaReprimidaVazio = arquivoDemandaReprimidaVazio;
	}

	public String getArquivoFilaVazio() {
		return arquivoFilaVazio;
	}

	public void setArquivoFilaVazio(String arquivoFilaVazio) {
		this.arquivoFilaVazio = arquivoFilaVazio;
	}

	public String getArquivoBaixadoPacientePorEspecialidadeVazio() {
		return arquivoBaixadoPacientePorEspecialidadeVazio;
	}

	public void setArquivoBaixadoPacientePorEspecialidadeVazio(String arquivoBaixadoPacientePorEspecialidadeVazio) {
		this.arquivoBaixadoPacientePorEspecialidadeVazio = arquivoBaixadoPacientePorEspecialidadeVazio;
	}

	public String getArquivoBaixadoTempoDeEsperaPorProcedimentoVazio() {
		return arquivoBaixadoTempoDeEsperaPorProcedimentoVazio;
	}

	public void setArquivoBaixadoTempoDeEsperaPorProcedimentoVazio(
			String arquivoBaixadoTempoDeEsperaPorProcedimentoVazio) {
		this.arquivoBaixadoTempoDeEsperaPorProcedimentoVazio = arquivoBaixadoTempoDeEsperaPorProcedimentoVazio;
	}

	public String getArquivoTransferenciasVazio() {
		return arquivoTransferenciasVazio;
	}

	public void setArquivoTransferenciasVazio(String arquivoTransferenciasVazio) {
		this.arquivoTransferenciasVazio = arquivoTransferenciasVazio;
	}

	public String getArquivoSaidasBaixadoVazio() {
		return arquivoSaidasBaixadoVazio;
	}

	public void setArquivoSaidasBaixadoVazio(String arquivoSaidasBaixadoVazio) {
		this.arquivoSaidasBaixadoVazio = arquivoSaidasBaixadoVazio;
	}

	public String getArquivoSaidasVazio() {
		return arquivoSaidasVazio;
	}

	public void setArquivoSaidasVazio(String arquivoSaidasVazio) {
		this.arquivoSaidasVazio = arquivoSaidasVazio;
	}

	public String getArquivoEntradasVazio() {
		return arquivoEntradasVazio;
	}

	public void setArquivoEntradasVazio(String arquivoEntradasVazio) {
		this.arquivoEntradasVazio = arquivoEntradasVazio;
	}

	public String getArquivoEntradasBaixadoVazio() {
		return arquivoEntradasBaixadoVazio;
	}

	public void setArquivoEntradasBaixadoVazio(String arquivoEntradasBaixadoVazio) {
		this.arquivoEntradasBaixadoVazio = arquivoEntradasBaixadoVazio;
	}
}
