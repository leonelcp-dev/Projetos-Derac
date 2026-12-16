package modelosDados;

import dadosGerais.ParametrosArquivoGEFICTempoDeEsperaPorProcedimento;

public class TempoDeEsperaPorProcedimentoGEFIC 
{

	@ExcelColumn(header = "Estabelecimento")
	private String estabelecimento;
	
	@ExcelColumn(header = "Especialidade")
	private String especialidade;
	
	@ExcelColumn(header = "Subespecialidade")
	private String subespecialidade;
	
	@ExcelColumn(header = "Procedimento")
	private String procedimento;
	
	@ExcelColumn(header = "Quantidade de pacientes")
	private String quantidadePacientes;
	
	@ExcelColumn(header = "Tempo médio de espera")
	private String tempoMedioEspera;
	
	@ExcelColumn(header = "Tempo máximo de espera")
	private String tempoMaximoEspera;
	
	private int tempoMaximoEsperaNumerico;
	private int tempoMedioEsperaNumerico;
	
	private int procedimentosRealizados;
	private int realizadosPorTempoDeEspera;
	private int pacientesNaFila;
	private int tempoMedioDeEspera;
	private int tempoMaximoDeEspera;
	private String situacaoTempoMedioDeEspera;
	private String situacaoTempoMaximoDeEspera;
	
	private boolean utilizadoNaComparacao;
	
	public TempoDeEsperaPorProcedimentoGEFIC()
	{
		procedimentosRealizados = 0;
		realizadosPorTempoDeEspera = 0;
		pacientesNaFila = 0;
		tempoMedioDeEspera = 0;	
		tempoMaximoDeEspera = 0;
		utilizadoNaComparacao = false;
	}
	
	public String getEspecialidade() {
		return especialidade;
	}

	public void setEspecialidade(String especialidade) {
		this.especialidade = especialidade;
	}
	
	public String getSubespecialidade() {
		return subespecialidade;
	}

	public void setSubespecialidade(String subespecialidade) {
		this.subespecialidade = subespecialidade;
	}

	public String getEstabelecimento() {
		return estabelecimento;
	}

	public void setEstabelecimento(String estabelecimento) {
		this.estabelecimento = estabelecimento;
	}
	
	public String getProcedimento() {
		return procedimento;
	}

	public void setProcedimento(String procedimento) {
		this.procedimento = procedimento;
	}

	public int getTempoMaximoEsperaNumerico() {
		return tempoMaximoEsperaNumerico;
	}

	public void setTempoMaximoEsperaNumerico(int tempoMaximoEsperaNumerico) {
		this.tempoMaximoEsperaNumerico = tempoMaximoEsperaNumerico;
	}

	public String getQuantidadePacientes() {
		return quantidadePacientes;
	}

	public void setQuantidadePacientes(String quantidadePacientes) {
		this.quantidadePacientes = quantidadePacientes;
	}

	public String getTempoMaximoEspera() {
		return tempoMaximoEspera;
	}

	public void setTempoMaximoEspera(String tempoMaximoEspera) {
		this.tempoMaximoEspera = tempoMaximoEspera;
	}

	public String getTempoMedioEspera() {
		return tempoMedioEspera;
	}

	public void setTempoMedioEspera(String tempoMedioEspera) {
		this.tempoMedioEspera = tempoMedioEspera;
	}

	public int getTempoMedioEsperaNumerico() {
		return tempoMedioEsperaNumerico;
	}

	public void setTempoMedioEsperaNumerico(int tempoMedioEsperaNumerico) {
		this.tempoMedioEsperaNumerico = tempoMedioEsperaNumerico;
	}

	public int getProcedimentosRealizados() {
		return procedimentosRealizados;
	}

	public void setProcedimentosRealizados(int procedimentosRealizados) {
		this.procedimentosRealizados = procedimentosRealizados;
	}

	public int getRealizadosPorTempoDeEspera() {
		return realizadosPorTempoDeEspera;
	}

	public void setRealizadosPorTempoDeEspera(int realizadosPorTempoDeEspera) {
		this.realizadosPorTempoDeEspera = realizadosPorTempoDeEspera;
	}

	public int getPacientesNaFila() {
		return pacientesNaFila;
	}
	
	public void incrementarProcedimentosRealizados()
	{
		procedimentosRealizados++;
	}
	
	public void incrementarProcedimentosRealizadosNoTempoDeEspera()
	{
		realizadosPorTempoDeEspera++;
	}

	public void setPacientesNaFila(int pacientesNaFila) {
		this.pacientesNaFila = pacientesNaFila;
		this.quantidadePacientes = Integer.toString(pacientesNaFila);
	}

	public int getTempoMedioDeEspera() {
		return tempoMedioDeEspera;
	}

	public void setTempoMedioDeEspera(int tempoMedioDeEspera) {
		this.tempoMedioDeEspera = tempoMedioDeEspera;
		this.tempoMedioEspera = Integer.toString(tempoMedioDeEspera) + " " + ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.TEXTO_DIAS.getDescricao();
	}

	public int getTempoMaximoDeEspera() {
		return tempoMaximoDeEspera;
	}

	public void setTempoMaximoDeEspera(int tempoMaximoDeEspera) {
		this.tempoMaximoDeEspera = tempoMaximoDeEspera;
		this.tempoMaximoEspera = Integer.toString(tempoMaximoDeEspera) + " " + ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.TEXTO_DIAS.getDescricao();
	}

	public String getSituacaoTempoMedioDeEspera() {
		return situacaoTempoMedioDeEspera;
	}

	public void setSituacaoTempoMedioDeEspera(String situacaoTempoMedioDeEspera) {
		this.situacaoTempoMedioDeEspera = situacaoTempoMedioDeEspera;
	}

	public String getSituacaoTempoMaximoDeEspera() {
		return situacaoTempoMaximoDeEspera;
	}

	public void setSituacaoTempoMaximoDeEspera(String situacaoTempoMaximoDeEspera) {
		this.situacaoTempoMaximoDeEspera = situacaoTempoMaximoDeEspera;
	}

	public boolean isUtilizadoNaComparacao() {
		return utilizadoNaComparacao;
	}

	public void setUtilizadoNaComparacao(boolean utilizadoNaComparacao) {
		this.utilizadoNaComparacao = utilizadoNaComparacao;
	}
}
