package modulosGEFIC;

import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;

import javax.swing.JOptionPane;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.csv.DuplicateHeaderMode;
import org.openqa.selenium.WebDriver;

import com.sun.jna.platform.win32.Shell32Util;
import com.sun.jna.platform.win32.ShlObj;

import dadosGerais.IdentificadoresPaginaWebGEFIC;
import dadosGerais.IdentificadoresPaginaWebSIRESP;
import dadosGerais.IdentificadoresPastasCompartilhadasCDIDRGEFIC;
import dadosGerais.IdentificadoresPastasCompartilhadasCDIDRUrgencia;
import dadosGerais.MesesFormatados;
import dadosGerais.ParametrosArquivoGEFICFilas;
import dadosGerais.ParametrosArquivoGEFICFilasRelatorio;
import dadosGerais.ParametrosArquivoGEFICSaidaPacientes;
import dadosGerais.ParametrosArquivoGEFICSaidaPacientesAgrupado;
import dadosGerais.ParametrosArquivoGEFICSaidaPacientesAnalitico;
import dadosGerais.ParametrosArquivoGEFICTransferenciaPacientes;
import dadosGerais.ParametrosArquivoUrgenciaPlanilhaFinalizadoAgrupado;
import interacao_externa.AcoesArquivoExcel;
import interacao_externa.AcoesGeraisPaginaWeb;
import interacao_externa.ExcelBinder;
import modelosDados.CelulaExcel;
import modelosDados.DadoAnaliticoSaidaPacienteGEFIC;
import modelosDados.EntidadeGEFIC;
import modelosDados.TransferenciasGEFIC;
import tratamentoDeArquivos.Arquivo;
import tratamentoDeArquivos.Pasta;
import utils.Utils;

public class RelatoriosGEFIC
{
	
	private String pastaBase;
	private String pastaDownloads;
	private String pastaBaseDadosGEFIC;
	private String ambiente;
	private MesesFormatados meses;
	private IdentificadoresPastasCompartilhadasCDIDRGEFIC diretoriosCDIDR;
	
	public RelatoriosGEFIC() 
	{
		meses = new MesesFormatados();
	}	
	
	public RelatoriosGEFIC(String pastaBase, String pastaDownloads, String ambiente)
	{
		this.pastaBase = pastaBase;
		this.pastaDownloads = pastaDownloads;
		this.ambiente = ambiente;
		
		meses = new MesesFormatados();
		
		diretoriosCDIDR = IdentificadoresPastasCompartilhadasCDIDRGEFIC.valueOf(ambiente.toUpperCase());
		
    	try {
			
    		String documentos = Shell32Util.getFolderPath(ShlObj.CSIDL_MYDOCUMENTS);
    		
			Reader reader = null;
			
			if(ambiente.equals("TESTE"))
			{
				//reader = new InputStreamReader(new FileInputStream(pastaBase + "\\Documents\\SIRESP\\parametros_pasta.csv"), StandardCharsets.ISO_8859_1);
				reader = new InputStreamReader(new FileInputStream(documentos + "\\SIRESP\\parametros_pasta.csv"), StandardCharsets.ISO_8859_1);
			}
			else if(ambiente.equals("PRODUCAO"))
			{
				reader = new InputStreamReader(new FileInputStream(documentos + "\\SIRESP\\parametros_pasta.csv"), StandardCharsets.ISO_8859_1);
				//reader = new InputStreamReader(new FileInputStream(pastaBase + "\\Documents\\SIRESP\\parametros_pasta.csv"), StandardCharsets.ISO_8859_1);
				//reader = new InputStreamReader(new FileInputStream("parametros_pasta.csv"), StandardCharsets.ISO_8859_1);
			}
				
			if(reader == null)
			{
				JOptionPane.showMessageDialog(null, "Não foi informado o ambiente da execução");
			}
			
			CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter(';').setQuote('"').setHeader().setSkipHeaderRecord(true).setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_ALL).build();
			
			HashMap<String, String> mapaDePastas = new HashMap<String, String>();
			
			Iterable<CSVRecord> registros = format.parse(reader);
			for(CSVRecord registro : registros)						
			{
				mapaDePastas.put(registro.get(0) + registro.get(1), registro.get(2));
			}
			
			if(mapaDePastas.containsKey(ambiente + IdentificadoresPastasCompartilhadasCDIDRGEFIC.REFERENCIA_PASTAS_MONITORAMENTO_GEFIC.getTextoIdentificador()))
				pastaBaseDadosGEFIC = pastaBase + "\\" + mapaDePastas.get(ambiente + IdentificadoresPastasCompartilhadasCDIDRGEFIC.REFERENCIA_PASTAS_MONITORAMENTO_GEFIC.getTextoIdentificador());
			else
			{
				JOptionPane.showMessageDialog(null, "Não foi identificada a localização da pasta Ambulatorial compartilhada");
			}
			
			
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			
			JOptionPane.showMessageDialog(null, "Erro ao encontrar o arquivos de parâmetros da pasta");
		}
	}
	
	public String baixarFilaNominalCompleta(WebDriver driver, boolean separarPorStatus, boolean ehOPM, LocalDate data)
	{
		AcoesGeraisPaginaWeb paginaWeb = new AcoesGeraisPaginaWeb();
		ArrayList<String> opcoes = new ArrayList<String>();
		
		String dataFormatada = data.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
		
		if(ehOPM)
		{
			opcoes.add("Filas OPM");
		}
		else
		{
			opcoes.add("Filas");
		}
		
		ArrayList<String> listaStatus = new ArrayList<String>();
		if(separarPorStatus)
		{
			listaStatus.add(IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_AGUARDANDO_NA_FILA.getTextoIdentificador());
			
			if(ehOPM)
				listaStatus.add(IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_ENTREGA_REALIZADA.getTextoIdentificador());
			else
				listaStatus.add(IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_PROCEDIMENTO_REALIZADO.getTextoIdentificador());
			
			listaStatus.add(IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_REGISTRO_CANCELADO.getTextoIdentificador());
		}
		else
		{
			listaStatus.add(IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_TODOS.getTextoIdentificador());
		}
			
		paginaWeb.clicarMenuULPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_MENU_PRINCIPAL.getTextoIdentificador(), opcoes);
		
		while(paginaWeb.elementoEstaVisivelPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_AGUARDANDO.getTextoIdentificador()));
		
		selecionarTodosCampos(driver, paginaWeb);
		
		for(String status : listaStatus)
		{
			paginaWeb.clicarLinkPeloXPath(driver, IdentificadoresPaginaWebGEFIC.XPATH_FILAS_FILTRO_STATUS.getTextoIdentificador());
			
			paginaWeb.selecionarItemSelectULLIPeloTextoVisivelDeUmaLinhaPeloXPath(driver, IdentificadoresPaginaWebGEFIC.XPATH_FILAS_FILTRO_STATUS_UL.getTextoIdentificador(), status);
			
			//while(paginaWeb.elementoEstaVisivelPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_AGUARDANDO.getTextoIdentificador()));
			while(paginaWeb.elementoEstaVisivelPeloClassName(driver, IdentificadoresPaginaWebGEFIC.CLASS_NAME_AGUARDANDO.getTextoIdentificador()));
			
			Arquivo arquivoBaixado = baixarArquivos(driver, paginaWeb, IdentificadoresPaginaWebGEFIC.ID_FILAS_BOTAO_EXCEL.getTextoIdentificador(), ParametrosArquivoGEFICFilas.EXTENSAO_ARQUIVO_RELATORIO_BAIXADO.getDescricao());
			//paginaWeb.clicarBotaoSubmit(driver, IdentificadoresPaginaWebGEFIC.ID_FILAS_BOTAO_EXCEL.getTextoIdentificador(), "id");
			
			String nomeArquivo = "";
			if(ehOPM)
			{
				nomeArquivo = ParametrosArquivoGEFICFilas.NOME_ARQUIVO_FILA_OPM.getDescricao().replace(ParametrosArquivoGEFICFilas.MASCARA_DATA_DOWNLOAD.getDescricao(), dataFormatada).replace(ParametrosArquivoGEFICFilas.MASCARA_STATUS.getDescricao(), status);
				arquivoBaixado.renomear(nomeArquivo);
			}
			else
			{
				nomeArquivo = ParametrosArquivoGEFICFilas.NOME_ARQUIVO_FILA_GERAL.getDescricao().replace(ParametrosArquivoGEFICFilas.MASCARA_DATA_DOWNLOAD.getDescricao(), dataFormatada).replace(ParametrosArquivoGEFICFilas.MASCARA_STATUS.getDescricao(), status);
				arquivoBaixado.renomear(nomeArquivo);				
			}
			
			moverParaPastaFilas(arquivoBaixado, data);
			
			//while(paginaWeb.elementoEstaVisivelPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_AGUARDANDO.getTextoIdentificador()));
			while(paginaWeb.elementoEstaVisivelPeloClassName(driver, IdentificadoresPaginaWebGEFIC.CLASS_NAME_AGUARDANDO.getTextoIdentificador()));
			
			try {
				Thread.sleep(10000);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
		}
		
		return "";
	}
	
	public String baixarQuantidadeDePacientesPorServico(WebDriver driver, boolean ehOPM, LocalDate data)
	{
		AcoesGeraisPaginaWeb paginaWeb = new AcoesGeraisPaginaWeb();
		ArrayList<String> opcoes = new ArrayList<String>();
		
		String dataFormatada = data.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
		
		if(ehOPM)
		{
			opcoes.add("Quantidade de pacientes por serviço OPM");
		}
		else
		{
			opcoes.add("Quantidade de pacientes por serviço");
		}
		
		paginaWeb.clicarMenuULPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_MENU_PRINCIPAL.getTextoIdentificador(), opcoes);
		
		while(paginaWeb.elementoEstaVisivelPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_AGUARDANDO.getTextoIdentificador()));
		
		while(paginaWeb.elementoEstaVisivelPeloClassName(driver, IdentificadoresPaginaWebGEFIC.CLASS_NAME_AGUARDANDO.getTextoIdentificador()));
		
		Arquivo arquivoBaixado = baixarArquivos(driver, paginaWeb, IdentificadoresPaginaWebGEFIC.ID_RELATORIO_QUANTIDADE_PACIENTES_BOTAO_EXCEL.getTextoIdentificador(), ParametrosArquivoGEFICFilas.EXTENSAO_ARQUIVO_RELATORIO_BAIXADO.getDescricao());
		//paginaWeb.clicarBotaoSubmit(driver, IdentificadoresPaginaWebGEFIC.ID_FILAS_BOTAO_EXCEL.getTextoIdentificador(), "id");
		
		String nomeArquivo = "";
		if(ehOPM)
		{
			nomeArquivo = ParametrosArquivoGEFICFilas.NOME_ARQUIVO_PACIENTE_POR_ESPECIALIDADE_OPM.getDescricao().replace(ParametrosArquivoGEFICFilas.MASCARA_DATA_DOWNLOAD.getDescricao(), dataFormatada);
			arquivoBaixado.renomear(nomeArquivo);
		}
		else
		{
			nomeArquivo = ParametrosArquivoGEFICFilas.NOME_ARQUIVO_PACIENTE_POR_ESPECIALIDADE.getDescricao().replace(ParametrosArquivoGEFICFilas.MASCARA_DATA_DOWNLOAD.getDescricao(), dataFormatada);
			arquivoBaixado.renomear(nomeArquivo);				
		}
		
		moverParaPastaFilas(arquivoBaixado, data);
		//moverParaPastaFilasProcessadas(arquivoBaixado, data, ehOPM);
		
		//while(paginaWeb.elementoEstaVisivelPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_AGUARDANDO.getTextoIdentificador()));
		while(paginaWeb.elementoEstaVisivelPeloClassName(driver, IdentificadoresPaginaWebGEFIC.CLASS_NAME_AGUARDANDO.getTextoIdentificador()));
		
		try {
			Thread.sleep(10000);
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return "";
	}
	
	public String baixarTempoMedioDeEspera(WebDriver driver, boolean ehOPM, LocalDate data)
	{
		AcoesGeraisPaginaWeb paginaWeb = new AcoesGeraisPaginaWeb();
		ArrayList<String> opcoes = new ArrayList<String>();
		
		String dataFormatada = data.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
		
		if(ehOPM)
		{
			opcoes.add("Tempo médio de espera OPM");
		}
		else
		{
			opcoes.add("Tempo médio de espera");
		}
		
		paginaWeb.clicarMenuULPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_MENU_PRINCIPAL.getTextoIdentificador(), opcoes);
		
		while(paginaWeb.elementoEstaVisivelPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_AGUARDANDO.getTextoIdentificador()));
		
		paginaWeb.clicarRadioInputPeloId(driver, IdentificadoresPaginaWebGEFIC.ID_RELATORIO_TEMPO_MEDIO_ESPERA_OPCAO_PACIENTES_NA_FILA.getTextoIdentificador());
		
		while(paginaWeb.elementoEstaVisivelPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_AGUARDANDO.getTextoIdentificador()));
		
		paginaWeb.clicarRadioInputPeloId(driver, IdentificadoresPaginaWebGEFIC.ID_RELATORIO_TEMPO_MEDIO_ESPERA_OPCAO_POR_PROCEDIMENTO.getTextoIdentificador());
		
		while(paginaWeb.elementoEstaVisivelPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_AGUARDANDO.getTextoIdentificador()));
		
		while(paginaWeb.elementoEstaVisivelPeloClassName(driver, IdentificadoresPaginaWebGEFIC.CLASS_NAME_AGUARDANDO.getTextoIdentificador()));
		
		Arquivo arquivoBaixado = baixarArquivos(driver, paginaWeb, IdentificadoresPaginaWebGEFIC.ID_RELATORIO_TEMPO_MEDIO_ESPERA_BOTAO_EXCEL.getTextoIdentificador(), ParametrosArquivoGEFICFilas.EXTENSAO_ARQUIVO_RELATORIO_BAIXADO.getDescricao());
		//paginaWeb.clicarBotaoSubmit(driver, IdentificadoresPaginaWebGEFIC.ID_FILAS_BOTAO_EXCEL.getTextoIdentificador(), "id");
		
		String nomeArquivo = "";
		if(ehOPM)
		{
			nomeArquivo = ParametrosArquivoGEFICFilas.NOME_ARQUIVO_TEMPO_ESPERA_POR_PROCEDIMENTO_OPM.getDescricao().replace(ParametrosArquivoGEFICFilas.MASCARA_DATA_DOWNLOAD.getDescricao(), dataFormatada);
			arquivoBaixado.renomear(nomeArquivo);
		}
		else
		{
			nomeArquivo = ParametrosArquivoGEFICFilas.NOME_ARQUIVO_TEMPO_ESPERA_POR_PROCEDIMENTO.getDescricao().replace(ParametrosArquivoGEFICFilas.MASCARA_DATA_DOWNLOAD.getDescricao(), dataFormatada);
			arquivoBaixado.renomear(nomeArquivo);				
		}
		
		
		moverParaPastaFilas(arquivoBaixado, data);
		//moverParaPastaFilasProcessadas(arquivoBaixado, data, ehOPM);
		
		//while(paginaWeb.elementoEstaVisivelPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_AGUARDANDO.getTextoIdentificador()));
		while(paginaWeb.elementoEstaVisivelPeloClassName(driver, IdentificadoresPaginaWebGEFIC.CLASS_NAME_AGUARDANDO.getTextoIdentificador()));
		
		try {
			Thread.sleep(10000);
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return "";
	}
	
	public String baixarTransferencias(WebDriver driver, boolean ehOPM, LocalDate data)
	{
		AcoesGeraisPaginaWeb paginaWeb = new AcoesGeraisPaginaWeb();
		ArrayList<String> opcoes = new ArrayList<String>();
		
		String dataInicial = data.with(TemporalAdjusters.firstDayOfMonth()).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		String dataFinal = data.with(TemporalAdjusters.lastDayOfMonth()).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		
		String dataFormatada = data.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
		
		if(ehOPM)
		{
			opcoes.add("Quantidade de pacientes que fizeram transferência");
		}
		else
		{
			opcoes.add("Quantidade de pacientes que fizeram transferência");
		}
		
		paginaWeb.clicarMenuULPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_MENU_PRINCIPAL.getTextoIdentificador(), opcoes);
		
		while(paginaWeb.elementoEstaVisivelPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_AGUARDANDO.getTextoIdentificador()));
		
		//paginaWeb.preencherInputTextPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_RELATORIO_TRANSFERENCIAS_DATA_INICIAL.getTextoIdentificador(), dataInicial);
		paginaWeb.preencherInputTextPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_RELATORIO_TRANSFERENCIAS_DATA_FINAL.getTextoIdentificador(), dataFinal);
		paginaWeb.tirarFocoDoCampoTextoPeloXPath(driver, IdentificadoresPaginaWebGEFIC.XPATH_RELATORIO_TRANSFERENCIAS_DATA_FINAL.getTextoIdentificador());
		
		paginaWeb.clicarBotaoSubmit(driver, IdentificadoresPaginaWebGEFIC.ID_RELATORIO_TRANSFERENCIA_PACIENTES_BOTAO_PESQUISAR.getTextoIdentificador(), "id");
		
		while(paginaWeb.elementoEstaVisivelPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_AGUARDANDO.getTextoIdentificador()));
		
		Arquivo arquivoBaixado = baixarArquivos(driver, paginaWeb, IdentificadoresPaginaWebGEFIC.ID_RELATORIO_TRANSFERENCIA_PACIENTES_BOTAO_EXCEL.getTextoIdentificador(), ParametrosArquivoGEFICTransferenciaPacientes.EXTENSAO_ARQUIVO_RELATORIO_BAIXADO.getDescricao());
		
		//paginaWeb.clicarBotaoSubmit(driver, IdentificadoresPaginaWebGEFIC.ID_FILAS_BOTAO_EXCEL.getTextoIdentificador(), "id");
		
		String nomeArquivo = "";
		if(ehOPM)
		{
			nomeArquivo = ParametrosArquivoGEFICFilas.NOME_ARQUIVO_TRANSFERENCIAS.getDescricao().replace(ParametrosArquivoGEFICFilas.MASCARA_DATA_DOWNLOAD.getDescricao(), dataFormatada);
			arquivoBaixado.renomear(nomeArquivo);
		}
		else
		{
			nomeArquivo = ParametrosArquivoGEFICFilas.NOME_ARQUIVO_TRANSFERENCIAS.getDescricao().replace(ParametrosArquivoGEFICFilas.MASCARA_DATA_DOWNLOAD.getDescricao(), dataFormatada);
			arquivoBaixado.renomear(nomeArquivo);				
		}
		
		
		moverParaPastaFilas(arquivoBaixado, data);
		//moverParaPastaFilasProcessadas(arquivoBaixado, data, ehOPM);
		
		//while(paginaWeb.elementoEstaVisivelPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_AGUARDANDO.getTextoIdentificador()));
		while(paginaWeb.elementoEstaVisivelPeloClassName(driver, IdentificadoresPaginaWebGEFIC.CLASS_NAME_AGUARDANDO.getTextoIdentificador()));
		
		try {
			Thread.sleep(10000);
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return "";
	}
	
	public String baixarSaidas(WebDriver driver, boolean ehOPM, LocalDate data)
	{
		AcoesGeraisPaginaWeb paginaWeb = new AcoesGeraisPaginaWeb();
		ArrayList<String> opcoes = new ArrayList<String>();
		ArrayList<EntidadeGEFIC> entidades = new ArrayList<EntidadeGEFIC>();
		
		try {
			Reader reader = new InputStreamReader(new FileInputStream(pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getArquivoEntidades()), StandardCharsets.ISO_8859_1);

			String tipoUnidade;
			if(ehOPM)
			{
				tipoUnidade = IdentificadoresPastasCompartilhadasCDIDRGEFIC.TEXTO_IDENTIFICADOR_OPM.getTextoIdentificador();
			}
			else
			{
				tipoUnidade = IdentificadoresPastasCompartilhadasCDIDRGEFIC.TEXTO_IDENTIFICADOR_CIRURGIA_ELETIVA.getTextoIdentificador();
			}

			CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter(';').setQuote('"').setHeader().setSkipHeaderRecord(true).setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_ALL).build();
			
			Iterable<CSVRecord> registros = format.parse(reader);
			
			entidades = new ArrayList<EntidadeGEFIC>();

			for(CSVRecord registro : registros)						
			{
				if(registro.get(2).equals(tipoUnidade))
				{
					EntidadeGEFIC entidade = new EntidadeGEFIC(registro.get(0), registro.get(1), registro.get(2));
					entidades.add(entidade);
				}
			}
			reader.close();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		LocalDate inicioCompetencia = data.with(TemporalAdjusters.firstDayOfMonth());
		String dataInicial = data.with(TemporalAdjusters.firstDayOfMonth()).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		String dataFinal = data.with(TemporalAdjusters.lastDayOfMonth()).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		
		String dataFormatada = data.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
		String pastaTipoFila;
		
		if(ehOPM)
		{
			opcoes.add("Quantidade de saídas de pacientes OPM");
			pastaTipoFila = "OPM";
		}
		else
		{
			opcoes.add("Quantidade de saídas de pacientes");
			pastaTipoFila = "ELETIVAS";
		}
		
		paginaWeb.clicarMenuULPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_MENU_PRINCIPAL.getTextoIdentificador(), opcoes);
		
		while(paginaWeb.elementoEstaVisivelPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_AGUARDANDO.getTextoIdentificador()));
		
		paginaWeb.preencherInputTextPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_RELATORIO_SAIDAS_DATA_INICIAL.getTextoIdentificador(), "01/01/2018");
//		paginaWeb.preencherInputTextPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_RELATORIO_SAIDAS_DATA_INICIAL.getTextoIdentificador(), dataInicial);
		paginaWeb.preencherInputTextPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_RELATORIO_SAIDAS_DATA_FINAL.getTextoIdentificador(), dataFinal);
		paginaWeb.tirarFocoDoCampoTextoPeloXPath(driver, IdentificadoresPaginaWebGEFIC.XPATH_RELATORIO_SAIDAS_DATA_FINAL.getTextoIdentificador());
		
		paginaWeb.clicarRadioInputPeloId(driver, IdentificadoresPaginaWebGEFIC.ID_RELATORIO_SAIDA_PACIENTES_OPCAO_ANALITICO.getTextoIdentificador());
		while(paginaWeb.elementoEstaVisivelPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_AGUARDANDO.getTextoIdentificador()));
		
		paginaWeb.clicarRadioInputPeloId(driver, IdentificadoresPaginaWebGEFIC.ID_RELATORIO_SAIDA_PACIENTES_OPCAO_POR_PROCEDIMENTO.getTextoIdentificador());
		while(paginaWeb.elementoEstaVisivelPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_AGUARDANDO.getTextoIdentificador()));
		
		String pastaArquivoVazio = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaAutomatizacao();
    	Arquivo arquivo = new Arquivo(pastaArquivoVazio, diretoriosCDIDR.getArquivoSaidasBaixadoVazio());
    			    	
		String nomeArquivo = "";
		if(ehOPM)
		{
			nomeArquivo = ParametrosArquivoGEFICFilas.NOME_ARQUIVO_SAIDAS_OPM.getDescricao().replace(ParametrosArquivoGEFICFilas.MASCARA_DATA_DOWNLOAD.getDescricao(), dataFormatada);
		}
		else
		{
			nomeArquivo = ParametrosArquivoGEFICFilas.NOME_ARQUIVO_SAIDAS.getDescricao().replace(ParametrosArquivoGEFICFilas.MASCARA_DATA_DOWNLOAD.getDescricao(), dataFormatada);
		}
		
		arquivo.CopiarArquivo(pastaArquivoVazio + "\\" + nomeArquivo);
		arquivo = new Arquivo(pastaArquivoVazio, nomeArquivo);
		
		AcoesArquivoExcel arquivoExcel = new AcoesArquivoExcel(arquivo.getCaminhoCompleto(), 0);
		arquivoExcel.abrirPlanilha(ParametrosArquivoGEFICSaidaPacientesAgrupado.NOME_PLANILHA.getDescricao(), 0);
		ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
		
		int linhaInicialArquivo = ParametrosArquivoGEFICSaidaPacientesAgrupado.LINHA_INICIAL_ARQUIVO.getIndice();
		
		for(EntidadeGEFIC estabelecimento : entidades)
		{
			paginaWeb.clicarLinkPeloXPath(driver, IdentificadoresPaginaWebGEFIC.XPATH_RELATORIO_SAIDAS_ESTABELECIMENTO.getTextoIdentificador());
			
			ArrayList<String> opcoesEstabelecimentos = new ArrayList<String>();
			opcoesEstabelecimentos.add(estabelecimento.getNomeGEFIC());
			
			while(paginaWeb.elementoEstaVisivelPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_AGUARDANDO_SAIDA.getTextoIdentificador()));
			
			try {
				Thread.sleep(1000);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
			//paginaWeb.clicarMenuULPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_MENU_PRINCIPAL.getTextoIdentificador(), opcoesEstabelecimentos);
			
			paginaWeb.selecionarItemSelectULLIPeloTitleDeUmaLinhaPeloXPath(driver, IdentificadoresPaginaWebGEFIC.XPATH_RELATORIO_SAIDAS_UL_ESTABELECIMENTO.getTextoIdentificador(), estabelecimento.getNomeGEFIC());
			
			System.out.println(estabelecimento.getNomeGEFIC());
			
			while(paginaWeb.elementoEstaVisivelPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_AGUARDANDO_SAIDA.getTextoIdentificador()));
			
			try {
				Thread.sleep(1000);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
			if(paginaWeb.obterValorDeUmAtributoDeUmElementoPeloXPath(driver, IdentificadoresPaginaWebGEFIC.XPATH_RELATORIO_SAIDAS_ESTABELECIMENTO.getTextoIdentificador(), "title").equals(estabelecimento.getNomeGEFIC()))
			{				
				paginaWeb.clicarBotaoSubmit(driver, IdentificadoresPaginaWebGEFIC.ID_RELATORIO_SAIDA_PACIENTES_BOTAO_PESQUISAR.getTextoIdentificador(), "id");
				while(paginaWeb.elementoEstaVisivelPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_AGUARDANDO_SAIDA.getTextoIdentificador()));
				
				try {
					Thread.sleep(2000);
				} catch (InterruptedException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				
				Arquivo arquivoBaixado = baixarArquivos(driver, paginaWeb, IdentificadoresPaginaWebGEFIC.ID_RELATORIO_SAIDA_PACIENTES_BOTAO_EXCEL.getTextoIdentificador(), ParametrosArquivoGEFICSaidaPacientes.EXTENSAO_ARQUIVO_RELATORIO_BAIXADO.getDescricao());
				
				ArrayList<DadoAnaliticoSaidaPacienteGEFIC> dadosSaidaPaciente = new ArrayList<DadoAnaliticoSaidaPacienteGEFIC>();
				
		    	try (FileInputStream in = new FileInputStream(arquivoBaixado.getCaminhoCompleto())) {
		    		dadosSaidaPaciente = ExcelBinder.readSheet(in, DadoAnaliticoSaidaPacienteGEFIC.class, 0, ParametrosArquivoGEFICSaidaPacientesAnalitico.LINHA_INICIAL_ARQUIVO.getIndice() - 1, true);
		        }
				catch(Exception e)
				{
					e.printStackTrace();
					return null;
					
				}
		    	
		    	for(DadoAnaliticoSaidaPacienteGEFIC saidaPaciente : dadosSaidaPaciente)
		    	{
		    		celulas.addAll(criarLinhaSaida(saidaPaciente, linhaInicialArquivo, estabelecimento.getNomeGEFIC(), inicioCompetencia));
		    		linhaInicialArquivo++;
		    	}
				
				
				arquivoBaixado.apagar();
				paginaWeb.clicarLinkPeloCSSSelector(driver, IdentificadoresPaginaWebGEFIC.CLASS_RELATORIO_SAIDAS_REMOVER_ESTABELECIMENTO_SELECIONADO.getTextoIdentificador());
			}	
	
			while(paginaWeb.elementoEstaVisivelPeloClassName(driver, IdentificadoresPaginaWebGEFIC.CLASS_NAME_AGUARDANDO.getTextoIdentificador()));
			
			try {
				Thread.sleep(10000);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}		
		
		}
		
		arquivoExcel.gravarDadosEmCelula(ParametrosArquivoGEFICSaidaPacientesAgrupado.NOME_PLANILHA.getDescricao(), celulas, true, false, ParametrosArquivoGEFICSaidaPacientesAgrupado.LINHA_INICIAL_ARQUIVO.getIndice(), null);
		moverParaPastaFilas(arquivo, data);
		
		return "";
	}
	
	public String baixarEntradas(WebDriver driver, boolean ehOPM, LocalDate data)
	{
		AcoesGeraisPaginaWeb paginaWeb = new AcoesGeraisPaginaWeb();
		ArrayList<String> opcoes = new ArrayList<String>();
		ArrayList<EntidadeGEFIC> entidades = new ArrayList<EntidadeGEFIC>();
		
		try {
			Reader reader = new InputStreamReader(new FileInputStream(pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getArquivoEntidades()), StandardCharsets.ISO_8859_1);

			String tipoUnidade;
			if(ehOPM)
			{
				tipoUnidade = IdentificadoresPastasCompartilhadasCDIDRGEFIC.TEXTO_IDENTIFICADOR_OPM.getTextoIdentificador();
			}
			else
			{
				tipoUnidade = IdentificadoresPastasCompartilhadasCDIDRGEFIC.TEXTO_IDENTIFICADOR_CIRURGIA_ELETIVA.getTextoIdentificador();
			}

			CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter(';').setQuote('"').setHeader().setSkipHeaderRecord(true).setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_ALL).build();
			
			Iterable<CSVRecord> registros = format.parse(reader);
			
			entidades = new ArrayList<EntidadeGEFIC>();

			for(CSVRecord registro : registros)						
			{
				if(registro.get(2).equals(tipoUnidade))
				{
					EntidadeGEFIC entidade = new EntidadeGEFIC(registro.get(0), registro.get(1), registro.get(2));
					entidades.add(entidade);
				}
			}
			reader.close();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		LocalDate inicioCompetencia = data.with(TemporalAdjusters.firstDayOfMonth());
		String dataInicial = data.with(TemporalAdjusters.firstDayOfMonth()).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		String dataFinal = data.with(TemporalAdjusters.lastDayOfMonth()).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		
		String dataFormatada = data.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
		String pastaTipoFila;
		
		if(ehOPM)
		{
			opcoes.add("Quantidade de entradas de pacientes OPM");
			pastaTipoFila = "OPM";
		}
		else
		{
			opcoes.add("Quantidade de entradas de pacientes");
			pastaTipoFila = "ELETIVAS";
		}
		
		paginaWeb.clicarMenuULPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_MENU_PRINCIPAL.getTextoIdentificador(), opcoes);
		
		while(paginaWeb.elementoEstaVisivelPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_AGUARDANDO.getTextoIdentificador()));
		
		paginaWeb.preencherInputTextPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_RELATORIO_ENTRADAS_DATA_INICIAL.getTextoIdentificador(), "01/01/2018");
//		paginaWeb.preencherInputTextPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_RELATORIO_SAIDAS_DATA_INICIAL.getTextoIdentificador(), dataInicial);
		paginaWeb.preencherInputTextPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_RELATORIO_ENTRADAS_DATA_FINAL.getTextoIdentificador(), dataFinal);
		paginaWeb.tirarFocoDoCampoTextoPeloXPath(driver, IdentificadoresPaginaWebGEFIC.XPATH_RELATORIO_SAIDAS_DATA_FINAL.getTextoIdentificador());
		
		paginaWeb.clicarRadioInputPeloId(driver, IdentificadoresPaginaWebGEFIC.ID_RELATORIO_ENTRADA_PACIENTES_OPCAO_ANALITICO.getTextoIdentificador());
		while(paginaWeb.elementoEstaVisivelPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_AGUARDANDO.getTextoIdentificador()));
		
		paginaWeb.clicarRadioInputPeloId(driver, IdentificadoresPaginaWebGEFIC.ID_RELATORIO_ENTRADA_PACIENTES_OPCAO_POR_PROCEDIMENTO.getTextoIdentificador());
		while(paginaWeb.elementoEstaVisivelPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_AGUARDANDO.getTextoIdentificador()));
		
		String pastaArquivoVazio = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaAutomatizacao();
    	Arquivo arquivo = new Arquivo(pastaArquivoVazio, diretoriosCDIDR.getArquivoEntradasBaixadoVazio());
    			    	
		String nomeArquivo = "";
		if(ehOPM)
		{
			nomeArquivo = ParametrosArquivoGEFICFilas.NOME_ARQUIVO_SAIDAS_OPM.getDescricao().replace(ParametrosArquivoGEFICFilas.MASCARA_DATA_DOWNLOAD.getDescricao(), dataFormatada);
		}
		else
		{
			nomeArquivo = ParametrosArquivoGEFICFilas.NOME_ARQUIVO_SAIDAS.getDescricao().replace(ParametrosArquivoGEFICFilas.MASCARA_DATA_DOWNLOAD.getDescricao(), dataFormatada);
		}
		
		arquivo.CopiarArquivo(pastaArquivoVazio + "\\" + nomeArquivo);
		arquivo = new Arquivo(pastaArquivoVazio, nomeArquivo);
		
		AcoesArquivoExcel arquivoExcel = new AcoesArquivoExcel(arquivo.getCaminhoCompleto(), 0);
		arquivoExcel.abrirPlanilha(ParametrosArquivoGEFICSaidaPacientesAgrupado.NOME_PLANILHA.getDescricao(), 0);
		ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
		
		int linhaInicialArquivo = ParametrosArquivoGEFICSaidaPacientesAgrupado.LINHA_INICIAL_ARQUIVO.getIndice();
		
		for(EntidadeGEFIC estabelecimento : entidades)
		{
			paginaWeb.clicarLinkPeloXPath(driver, IdentificadoresPaginaWebGEFIC.XPATH_RELATORIO_SAIDAS_ESTABELECIMENTO.getTextoIdentificador());
			
			ArrayList<String> opcoesEstabelecimentos = new ArrayList<String>();
			opcoesEstabelecimentos.add(estabelecimento.getNomeGEFIC());
			
			while(paginaWeb.elementoEstaVisivelPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_AGUARDANDO_SAIDA.getTextoIdentificador()));
			
			try {
				Thread.sleep(1000);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
			//paginaWeb.clicarMenuULPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_MENU_PRINCIPAL.getTextoIdentificador(), opcoesEstabelecimentos);
			
			paginaWeb.selecionarItemSelectULLIPeloTitleDeUmaLinhaPeloXPath(driver, IdentificadoresPaginaWebGEFIC.XPATH_RELATORIO_SAIDAS_UL_ESTABELECIMENTO.getTextoIdentificador(), estabelecimento.getNomeGEFIC());
			
			System.out.println(estabelecimento.getNomeGEFIC());
			
			while(paginaWeb.elementoEstaVisivelPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_AGUARDANDO_SAIDA.getTextoIdentificador()));
			
			try {
				Thread.sleep(1000);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
			if(paginaWeb.obterValorDeUmAtributoDeUmElementoPeloXPath(driver, IdentificadoresPaginaWebGEFIC.XPATH_RELATORIO_SAIDAS_ESTABELECIMENTO.getTextoIdentificador(), "title").equals(estabelecimento.getNomeGEFIC()))
			{				
				paginaWeb.clicarBotaoSubmit(driver, IdentificadoresPaginaWebGEFIC.ID_RELATORIO_SAIDA_PACIENTES_BOTAO_PESQUISAR.getTextoIdentificador(), "id");
				while(paginaWeb.elementoEstaVisivelPeloXPATH(driver, IdentificadoresPaginaWebGEFIC.XPATH_AGUARDANDO_SAIDA.getTextoIdentificador()));
				
				try {
					Thread.sleep(2000);
				} catch (InterruptedException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				
				Arquivo arquivoBaixado = baixarArquivos(driver, paginaWeb, IdentificadoresPaginaWebGEFIC.ID_RELATORIO_SAIDA_PACIENTES_BOTAO_EXCEL.getTextoIdentificador(), ParametrosArquivoGEFICSaidaPacientes.EXTENSAO_ARQUIVO_RELATORIO_BAIXADO.getDescricao());
				
				ArrayList<DadoAnaliticoSaidaPacienteGEFIC> dadosSaidaPaciente = new ArrayList<DadoAnaliticoSaidaPacienteGEFIC>();
				
		    	try (FileInputStream in = new FileInputStream(arquivoBaixado.getCaminhoCompleto())) {
		    		dadosSaidaPaciente = ExcelBinder.readSheet(in, DadoAnaliticoSaidaPacienteGEFIC.class, 0, ParametrosArquivoGEFICSaidaPacientesAnalitico.LINHA_INICIAL_ARQUIVO.getIndice() - 1, true);
		        }
				catch(Exception e)
				{
					e.printStackTrace();
					return null;
					
				}
		    	
		    	for(DadoAnaliticoSaidaPacienteGEFIC saidaPaciente : dadosSaidaPaciente)
		    	{
		    		celulas.addAll(criarLinhaSaida(saidaPaciente, linhaInicialArquivo, estabelecimento.getNomeGEFIC(), inicioCompetencia));
		    		linhaInicialArquivo++;
		    	}
				
				
				arquivoBaixado.apagar();
				paginaWeb.clicarLinkPeloCSSSelector(driver, IdentificadoresPaginaWebGEFIC.CLASS_RELATORIO_SAIDAS_REMOVER_ESTABELECIMENTO_SELECIONADO.getTextoIdentificador());
			}	
	
			while(paginaWeb.elementoEstaVisivelPeloClassName(driver, IdentificadoresPaginaWebGEFIC.CLASS_NAME_AGUARDANDO.getTextoIdentificador()));
			
			try {
				Thread.sleep(10000);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}		
		
		}
		
		arquivoExcel.gravarDadosEmCelula(ParametrosArquivoGEFICSaidaPacientesAgrupado.NOME_PLANILHA.getDescricao(), celulas, true, false, ParametrosArquivoGEFICSaidaPacientesAgrupado.LINHA_INICIAL_ARQUIVO.getIndice(), null);
		moverParaPastaFilas(arquivo, data);
		
		return "";
	}
	
	private ArrayList<CelulaExcel> criarLinhaSaida(DadoAnaliticoSaidaPacienteGEFIC saidaDaFila, int linha, String estabelecimento, LocalDate inicioCompetencia)
	{
		ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
		
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_ESTABELECIMENTO.getIndice(), estabelecimento, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_ESTABELECIMENTO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_COMPETENCIA.getIndice(), inicioCompetencia, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_COMPETENCIA.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_PACIENTE.getIndice(), saidaDaFila.getPaciente(), ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_PACIENTE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_DATA_SAIDA.getIndice(), LocalDate.parse(saidaDaFila.getDataSaida(), DateTimeFormatter.ofPattern(ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_DATA_SAIDA.getFormato())), ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_DATA_SAIDA.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_MOTIVO_SAIDA.getIndice(), saidaDaFila.getMotivoSaida(), ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_MOTIVO_SAIDA.getTipo()));
		
		if(saidaDaFila.getDataNascimento().equals(""))
		{
			celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_DATA_NASCIMENTO.getIndice(), "", "String"));
		}
		else
		{
			celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_DATA_NASCIMENTO.getIndice(), LocalDate.parse(saidaDaFila.getDataNascimento(), DateTimeFormatter.ofPattern(ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_DATA_NASCIMENTO.getFormato())), ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_DATA_NASCIMENTO.getTipo()));
		}
		if(saidaDaFila.getIdade().equals(""))
		{
			celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_IDADE.getIndice(), "", "String"));
		}
		else
		{
			celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_IDADE.getIndice(), Integer.parseInt(saidaDaFila.getIdade()), ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_IDADE.getTipo()));
		}
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_ESPECIALIDADE.getIndice(), saidaDaFila.getEspecialidade(), ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_ESPECIALIDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_SUBESPECIALIDADE.getIndice(), saidaDaFila.getSubespecialidade(), ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_SUBESPECIALIDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_PROCEDIMENTO.getIndice(), saidaDaFila.getProcedimento(), ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_PROCEDIMENTO.getTipo()));
		
		return celulas;
	}
	
	
	private String moverParaPastaFilas(Arquivo arquivo, LocalDate data)
	{
		String caminhoDaPasta = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaArquivosBaixados();
		caminhoDaPasta = caminhoDaPasta + "\\" + data.getYear();
		Pasta pasta = new Pasta(caminhoDaPasta, true);
		
		caminhoDaPasta = caminhoDaPasta + "\\" + meses.getMeses().get(data.getMonthValue() - 1).getMesNumero() + " - " + Utils.primeiraMaiuscula(meses.getMeses().get(data.getMonthValue() - 1).getMesDescricao()) + " de " + data.getYear();
		pasta = new Pasta(caminhoDaPasta, true);
		
		caminhoDaPasta = caminhoDaPasta + "\\" + data.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
		pasta = new Pasta(caminhoDaPasta, true);
		
		arquivo.mover(caminhoDaPasta + "\\" + arquivo.getNomeDoArquivo());
		
		return "";
	}
	
	private String copiarParaPastaFilas(Arquivo arquivo, LocalDate data)
	{
		String caminhoDaPasta = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaArquivosBaixados();
		caminhoDaPasta = caminhoDaPasta + "\\" + data.getYear();
		Pasta pasta = new Pasta(caminhoDaPasta, true);
		
		caminhoDaPasta = caminhoDaPasta + "\\" + meses.getMeses().get(data.getMonthValue() - 1).getMesNumero() + " - " + Utils.primeiraMaiuscula(meses.getMeses().get(data.getMonthValue() - 1).getMesDescricao()) + " de " + data.getYear();
		pasta = new Pasta(caminhoDaPasta, true);
		
		caminhoDaPasta = caminhoDaPasta + "\\" + data.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
		pasta = new Pasta(caminhoDaPasta, true);
		
		arquivo.CopiarArquivo(caminhoDaPasta + "\\" + arquivo.getNomeDoArquivo());
		
		return "";
	}
	
	private String moverParaPastaFilasProcessadas(Arquivo arquivo, LocalDate data, boolean ehOPM)
	{
		String pastaTipoFila;
		
		if(ehOPM)
			pastaTipoFila = "OPM";
		else
			pastaTipoFila = "ELETIVAS";
		
		String caminhoDaPasta = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getRelatoriosFechamento();
		caminhoDaPasta = caminhoDaPasta + "\\" + data.getYear();
		Pasta pasta = new Pasta(caminhoDaPasta, true);
		
		caminhoDaPasta = caminhoDaPasta + "\\" + meses.getMeses().get(data.getMonthValue() - 1).getMesNumero() + " - " + Utils.primeiraMaiuscula(meses.getMeses().get(data.getMonthValue() - 1).getMesDescricao()) + " de " + data.getYear();
		pasta = new Pasta(caminhoDaPasta, true);
		
		caminhoDaPasta = caminhoDaPasta + "\\" + data.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
		pasta = new Pasta(caminhoDaPasta, true);
		
		caminhoDaPasta = caminhoDaPasta + "\\" + pastaTipoFila;
		pasta = new Pasta(caminhoDaPasta, true);			
		
		arquivo.mover(caminhoDaPasta + "\\" + arquivo.getNomeDoArquivo());
		
		return "";
	}
	
	private Arquivo baixarArquivos(WebDriver driver, AcoesGeraisPaginaWeb paginaWeb, String idBotaoDownload, String extensaoArquivo) 
	{
		Pasta pastaOrigem = new Pasta(pastaDownloads, false);
		String ultimoRecente = pastaOrigem.arquivoRecentementeModificado();
		
		paginaWeb.clicarBotaoSubmit(driver, idBotaoDownload, "id");
		
		String arquivoMaisRecente;
			
		do
		{
			try {
				Thread.sleep(5000);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			arquivoMaisRecente = pastaOrigem.arquivoRecentementeModificado();
			
			System.out.println(arquivoMaisRecente + " ----- " + ultimoRecente);
		}while(arquivoMaisRecente.equals(ultimoRecente) || !arquivoMaisRecente.endsWith(extensaoArquivo));
			
		Arquivo arquivo = new Arquivo(pastaDownloads, arquivoMaisRecente);

		return arquivo;
	}
	
	private String selecionarTodosCampos(WebDriver driver, AcoesGeraisPaginaWeb paginaWeb)
	{
		paginaWeb.clicarLinkPeloXPath(driver, IdentificadoresPaginaWebGEFIC.XPATH_FILAS_BOTAO_MAIS_COLUNAS.getTextoIdentificador());
		
		for(int indice = 1; indice <= IdentificadoresPaginaWebGEFIC.XPATH_FILAS_CHECK_BOX_ACOES.getIndice(); indice++)
		{
			String xPathCheckBox = IdentificadoresPaginaWebGEFIC.XPATH_FILAS_CHECK_BOX_DINAMICO.getTextoIdentificador().replaceAll(IdentificadoresPaginaWebGEFIC.MASCARA_VALOR_DINAMICO.getTextoIdentificador(), String.valueOf(indice));
			
			if(!paginaWeb.elementoEstaSelecionadoPeloXPATH(driver, xPathCheckBox))
				paginaWeb.clicarLinkPeloXPath(driver, xPathCheckBox);
			
		}
		
		return "";
	}
	
}
