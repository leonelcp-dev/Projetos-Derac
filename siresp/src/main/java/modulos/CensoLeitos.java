package modulos;

import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.text.DateFormatter;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.csv.DuplicateHeaderMode;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.sun.jna.platform.win32.Shell32Util;
import com.sun.jna.platform.win32.ShlObj;

import dadosGerais.IdentificadoresPaginaWebSIRESP;
import dadosGerais.IdentificadoresPaginaWebSIRESPInicio;
import dadosGerais.IdentificadoresPastasCompartilhadasCDIDRLeitos;
import dadosGerais.IdentificadoresPastasCompartilhadasCDTI;
import dadosGerais.MesesFormatados;
import dadosGerais.ParametrosArquivoCenso;
import dadosGerais.ParametrosArquivoMacroCensoPlanilhaControle;
import interacao_externa.AcoesArquivoExcel;
import interacao_externa.AcoesGeraisPaginaWeb;
import interacao_externa.ConversaoHMTL_XLSX;
import interacao_externa.AcoesGeraisPaginaWeb.OpenStrategy;
import modelosDados.CelulaExcel;
import modelosDados.EntidadeLeito;
import modelosDados.LinhaCensoLeitos;
import tratamentoDeArquivos.Arquivo;
import tratamentoDeArquivos.Pasta;

/*
 * Nota: o censo dos leitos são monitorados 3 vezes ao dia, sendo que apenas o censo executado às 10:00 da manhã necessita da execução de consolidação dos leitos, arquivo 0 (zero).
 * O arquivo chamado 0 (zero) fica na pasta de cada entidade de acordo com nomenclatura pré estabelecida no DERAC
 * 
 * as demais execuções do censo se dão às 15:00 e 18:00 horas. Nestes dois casos não é necessária a consolidação do arquivo 0 (zero), os arquivos ficam salvos na pasta PRINT da entidade.
 * 
 * Estrutura de pastas do módulo de Censos
 * 
 * CENSO <ano>
 * 		<nomenclatura entidade> <ano>
 * 			<mês numérico> <mês descrito> <ano>
 * 				PRINT 15 e 18h
 * 				arquivo 0 (zero)
 * 				arquivos baixados às 10:00
 * 
 * Importante: de 10:00 até 11:00 é o horário combinado com as entidades para não alterarem o status do bloqueio de cada leito.
 * As rotinas de download do censo e de obtenção dos motivos do bloqueio deve finalizar até 11:00.
 * 
 * */


public class CensoLeitos {
	
	private String rotinaCompleta;
	private String pastaPrint;
	private String pastaPrintFormatada;
	private int mesCompetencia;
	private int anoCompetencia;
	private String pastaDestinoArquivos;
	private String pastaDownloads;
	private int execucao10Horas;
	private int execucaoCompleta;
	private String pastaBase;
	private String mesAnoExecucao;
	private MesesFormatados meses;
	private String pastaBaseMonitoramentoLeitosCDIDR;
	private DateTimeFormatter formatoDataCenso;
	private DateTimeFormatter formatoDataCensoDiario;
	private ArrayList<Integer> colunasComFormulasNoArquivoCenso;
	
	private IdentificadoresPastasCompartilhadasCDIDRLeitos diretoriosCDIDR;
	
	public CensoLeitos(String pastaBase, String pastaDownloads, String ambiente)
	{
		this.pastaBase = pastaBase;
		
		definirPastaCDIDR(ambiente);
		
		diretoriosCDIDR = IdentificadoresPastasCompartilhadasCDIDRLeitos.valueOf(ambiente.toUpperCase());
		
		LocalDateTime agora = LocalDateTime.now();
		
		pastaDestinoArquivos = pastaBaseMonitoramentoLeitosCDIDR + "\\" + diretoriosCDIDR.getPastaArquivosCensoAnual().replaceAll(IdentificadoresPastasCompartilhadasCDIDRLeitos.MASCARA_NOMES_DINAMICOS.getTextoIdentificador(), "" + agora.getYear());
		
		this.pastaDownloads = pastaDownloads;

		if(agora.getHour() == IdentificadoresPaginaWebSIRESPInicio.HORARIO_CENSO_ROTINA_COMPLETA.getIndice())
		{
			execucao10Horas = 0;
			execucaoCompleta = 0;
			rotinaCompleta = "Sim";
			pastaPrint = "";
			pastaPrintFormatada = "";
		}
		else
		{
			execucao10Horas = 1;
			execucaoCompleta = 1;
			rotinaCompleta = "Não";
			pastaPrint = "PRINT 15 e 18h";
			pastaPrintFormatada = "\\PRINT 15 e 18h\\";
		}
	}
	
	public CensoLeitos()
	{
		pastaBaseMonitoramentoLeitosCDIDR = null;
	}
	
	public String definirPastaCDIDR(String ambiente)
	{
		try {
			
			String documentos = Shell32Util.getFolderPath(ShlObj.CSIDL_MYDOCUMENTS);
			
			Reader reader = null;
			
			System.out.println(documentos);
			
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
			
			Thread.sleep(5000);
			
			if(reader == null)
			{
				JOptionPane.showMessageDialog(null, "Não foi informado o ambiente da execução");
				return "";
			}
			
			CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter(';').setQuote('"').setHeader().setSkipHeaderRecord(true).setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_ALL).build();
			
			HashMap<String, String> mapaDePastas = new HashMap<String, String>();
			
			Iterable<CSVRecord> registros = format.parse(reader);
			for(CSVRecord registro : registros)						
			{
				mapaDePastas.put(registro.get(0) + registro.get(1), registro.get(2));
			}
			
			if(mapaDePastas.containsKey(ambiente + IdentificadoresPastasCompartilhadasCDIDRLeitos.REFERENCIA_PASTAS_MONITORAMENTO_LEITOS_CDIDR.getTextoIdentificador()))
				pastaBaseMonitoramentoLeitosCDIDR = pastaBase + "\\" + mapaDePastas.get(ambiente + IdentificadoresPastasCompartilhadasCDIDRLeitos.REFERENCIA_PASTAS_MONITORAMENTO_LEITOS_CDIDR.getTextoIdentificador());
			else
			{
				JOptionPane.showMessageDialog(null, "Não foi identificada a localização da pasta Monitoramento de leitos compartilhada");
				return "";
			}
			
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			
			JOptionPane.showMessageDialog(null, "Erro ao encontrar o arquivos de parâmetros da pasta");
			return "";
		}
		
		return "";
   	}

	public String executarCenso(WebDriver driver, boolean ConsolidarMesEspecifico)
	{			
		formatoDataCenso = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		formatoDataCensoDiario = DateTimeFormatter.ofPattern("yyyy-MM-dd");
		
		String opcoesSimNao[] = {"Sim", "Não"};
		
				
		AcoesGeraisPaginaWeb paginaWeb = new AcoesGeraisPaginaWeb();
		
		ArrayList<String> opcoes = new ArrayList<>();
		opcoes.add("Internação");
		opcoes.add("Leito");
		
		LocalDate data = LocalDate.now();
		mesCompetencia = data.getMonthValue();
		anoCompetencia = data.getYear();
		
	
		//definindo a formatação dos meses para permitir que seja possível criar a estrutura das pastas
		meses = new MesesFormatados();
		
		if(pastaBaseMonitoramentoLeitosCDIDR == null)
		{
			pastaDestinoArquivos = JOptionPane.showInputDialog(null, "Insira o caminho completo da pasta onde se encontram os dados do censo", "Pasta de Destino dos Arquivos", JOptionPane.QUESTION_MESSAGE).trim();
		
			if(ConsolidarMesEspecifico)
			{
				mesAnoExecucao = JOptionPane.showInputDialog(null, "Insira os dados do mê/ano de processamento (MM/yyyy)", "Pasta de Download", JOptionPane.QUESTION_MESSAGE).trim();
				pastaDownloads = "";
				execucao10Horas = 0;
				
				data = LocalDate.parse("01/" + mesAnoExecucao, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
				mesCompetencia = data.getMonthValue();
				anoCompetencia = data.getYear();
			}
			else
			{
				pastaDownloads = JOptionPane.showInputDialog(null, "Insira o caminho completo da pasta onde os downloads são salvos", "Pasta de Download", JOptionPane.QUESTION_MESSAGE).trim();
				execucao10Horas = JOptionPane.showOptionDialog(null, "Favor informar se será realizada a rotina das 10 horas da manhã.", "Tipo de Execução", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null, opcoesSimNao, null);
			}
			System.out.println(execucaoCompleta);
			
			if(execucao10Horas == 0)
			{
				execucaoCompleta = JOptionPane.showOptionDialog(null, "Favor informar se será realizada a rotina completa com a execução da macro.", "Tipo de Execução", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null, opcoesSimNao, null);
				
				if(execucaoCompleta == 0)
				{
					rotinaCompleta = "Sim";
				}
				else
				{
					rotinaCompleta = "Não";
				}
				pastaPrint = "";
				pastaPrintFormatada = "";
			}
			else
			{
				rotinaCompleta = "Não";
				pastaPrint = "PRINT 15 e 18h";
				pastaPrintFormatada = "\\PRINT 15 e 18h\\";
			}
		}
		
		//definindo entidades para o censo de leitos
		ArrayList<EntidadeLeito> entidades = lerEntidades(pastaDestinoArquivos + "\\entidades.csv");
				
		
		try {
			Thread.sleep(2000);
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		System.out.println(IdentificadoresPaginaWebSIRESP.ID_FRAME_MENU.getTextoIdentificador());
		System.out.println(IdentificadoresPaginaWebSIRESP.ID_MENU.getTextoIdentificador());
		
		//paginaWeb.clicarMenuUL(driver, IdentificadoresPaginaWebSIRESP.ID_FRAME_MENU.getTextoIdentificador(), IdentificadoresPaginaWebSIRESP.ID_MENU.getTextoIdentificador(), opcoes);
		
		if(!ConsolidarMesEspecifico)
		{
			boolean visivel;
			do
			{
				try {
					Thread.sleep(1000);
				} catch (InterruptedException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				
				visivel = paginaWeb.clicarMenuUL(driver, 2, IdentificadoresPaginaWebSIRESP.ID_FRAME_MENU.getTextoIdentificador(), IdentificadoresPaginaWebSIRESP.ID_MENU.getTextoIdentificador(), opcoes, OpenStrategy.HOVER);;
			}while(!visivel);
			
			paginaWeb.trocarFrame(driver, IdentificadoresPaginaWebSIRESP.ID_FRAME_COMPONENTES.getTextoIdentificador());
			
			baixarArquivosCenso(driver, paginaWeb, entidades);
			
			buscarMotivoBloqueio(driver, paginaWeb, entidades);
			
			transferirArquivos(entidades);
		}
		
		if(rotinaCompleta.equals("Sim"))
			consolidarArquivoZero(entidades);
		
		if(pastaBaseMonitoramentoLeitosCDIDR == null)
			JOptionPane.showMessageDialog(null, "Processamento concluído com sucesso!");
		
		return "";	
	}
	
	private ArrayList<EntidadeLeito> lerEntidades(String nomeArquivo)
	{
		ArrayList<EntidadeLeito> entidades = new ArrayList();
		
        try (Reader reader = new FileReader(nomeArquivo);
             CSVParser csvParser = new CSVParser(reader, CSVFormat.Builder.create(CSVFormat.DEFAULT).setDelimiter(";").setHeader().setSkipHeaderRecord(true).build())) {

            // Itera sobre cada linha do arquivo CSV
            for (CSVRecord registro : csvParser) {
                // Acessa os valores pelos nomes dos cabeçalhos
                String siglaCenso = registro.get("Sigla Censo");
                String textoLeitosSIRESP = registro.get("Texto Leitos SIRESP");
                
                entidades.add(new EntidadeLeito(siglaCenso, textoLeitosSIRESP));
            }
            
            return entidades;

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
	}
	
	private String baixarArquivosCenso(WebDriver driver, AcoesGeraisPaginaWeb paginaWeb, ArrayList<EntidadeLeito> entidades) 
	{
		Pasta pastaOrigem = new Pasta(pastaDownloads, false);
		
		
		for(EntidadeLeito entidade : entidades)
		{
			String ultimoRecente = pastaOrigem.arquivoRecentementeModificado();
			
			paginaWeb.selecionarItemSelect(driver, IdentificadoresPaginaWebSIRESP.ID_LEITOS_FILTRO_UNIDADE.getTextoIdentificador(), entidade.getNomeSIRESP());
			
			while(!paginaWeb.obterValorSelecionadoDoSelect(driver, IdentificadoresPaginaWebSIRESP.ID_LEITOS_FILTRO_UNIDADE.getTextoIdentificador()).equals(entidade.getNomeSIRESP()))
			{
				try {
					Thread.sleep(1000);
				} catch (InterruptedException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				paginaWeb.selecionarItemSelect(driver, IdentificadoresPaginaWebSIRESP.ID_LEITOS_FILTRO_UNIDADE.getTextoIdentificador(), entidade.getNomeSIRESP());
			}
			
			paginaWeb.clicarBotaoSubmit(driver, IdentificadoresPaginaWebSIRESP.NAME_LEITOS_BOTAO_DOWNLOAD.getTextoIdentificador(), "name");
			
			String arquivoMaisRecente;
			
			do
			{
				try {
					Thread.sleep(10000);
				} catch (InterruptedException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				arquivoMaisRecente = pastaOrigem.arquivoRecentementeModificado();
				
				System.out.println(arquivoMaisRecente + " ----- " + ultimoRecente);
			}while(arquivoMaisRecente.equals(ultimoRecente) || !arquivoMaisRecente.endsWith(ParametrosArquivoCenso.EXTENSAO_ARQUIVO_CENSO.getDescricao()));
			
			Arquivo arquivo = new Arquivo(pastaDownloads, arquivoMaisRecente);
			arquivo.renomear(entidade.getNomePasta() + " " + arquivoMaisRecente);
			
			ultimoRecente = arquivo.getNomeDoArquivo();
			
			entidade.setArquivoBaixadoXLS(arquivo.getNomeDoArquivo());
			entidade.setCaminhoCompletoArquivoBaixadoXLS(arquivo.getCaminhoCompleto());
			
			entidade.setArquivoBaixadoXLSX(arquivo.getNomeDoArquivo() + "x");
			entidade.setCaminhoCompletoArquivoBaixadoXLSX(arquivo.getCaminhoCompleto()+"x");
		}
		
		return "";
	}
	
	private String buscarMotivoBloqueio(WebDriver driver, AcoesGeraisPaginaWeb paginaWeb, ArrayList<EntidadeLeito> entidades) 
	{
		
		for(EntidadeLeito entidade : entidades)
		{
			AcoesArquivoExcel arquivoExcelEntidade;
			
			//AcoesArquivoExcel arquivoExcelEntidade = new AcoesArquivoExcel(entidade.getCaminhoCompletoArquivoBaixadoXLS());
			//arquivoExcelEntidade.converterXLS_to_XLSX(entidade.getCaminhoCompletoArquivoBaixadoXLSX());
			//arquivoExcelEntidade.fecharArquivo();
			
			ConversaoHMTL_XLSX conversor = new ConversaoHMTL_XLSX();
			
			try
			{
				conversor.converterArquivo(entidade.getCaminhoCompletoArquivoBaixadoXLS(), entidade.getCaminhoCompletoArquivoBaixadoXLSX(), true);
			}catch(Exception e)
			{
				e.printStackTrace();
			}
			
			
			arquivoExcelEntidade = new AcoesArquivoExcel(entidade.getCaminhoCompletoArquivoBaixadoXLSX(), ParametrosArquivoCenso.LINHA_INICIAL_ARQUIVO_SIRESP.getIndice());
			
			if(arquivoExcelEntidade.isAberto())
			{
				paginaWeb.selecionarItemSelect(driver, IdentificadoresPaginaWebSIRESP.ID_LEITOS_FILTRO_UNIDADE.getTextoIdentificador(), entidade.getNomeSIRESP());
				
				while(!paginaWeb.obterValorSelecionadoDoSelect(driver, IdentificadoresPaginaWebSIRESP.ID_LEITOS_FILTRO_UNIDADE.getTextoIdentificador()).equals(entidade.getNomeSIRESP()))
				{
					paginaWeb.clicarBotaoSubmit(driver, IdentificadoresPaginaWebSIRESP.ID_LEITOS_BOTAO_BUSCAR.getTextoIdentificador(), "id");
					try {
						Thread.sleep(1000);
					} catch (InterruptedException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					paginaWeb.selecionarItemSelect(driver, IdentificadoresPaginaWebSIRESP.ID_LEITOS_FILTRO_UNIDADE.getTextoIdentificador(), entidade.getNomeSIRESP());
				}
				
				ArrayList<CelulaExcel> celulas = new ArrayList();
				
				for(int contLinha = ParametrosArquivoCenso.LINHA_INICIAL_ARQUIVO_SIRESP.getIndice(); contLinha < arquivoExcelEntidade.getUltimaLinhaPreenchida(); contLinha++)
				{
					String motivoDoBloqueio = "";
					String justificativaDoBloqueio = "";
					
					if(arquivoExcelEntidade.getValorDaCelulaString(contLinha, ParametrosArquivoCenso.INDICE_COLUNA_BLOQUEADO.getIndice()).equals(ParametrosArquivoCenso.TEXTO_CONFIRMA_BLOQUEIO.getDescricao()))
					{
						//preenchendo os filtros para buscar o motivo do bloqueio
						String especialidade = arquivoExcelEntidade.getValorDaCelulaString(contLinha, ParametrosArquivoCenso.INDICE_COLUNA_ESPECIALIDADE.getIndice());
						String descricaoLeito = arquivoExcelEntidade.getValorDaCelulaString(contLinha, ParametrosArquivoCenso.INDICE_COLUNA_DESCRICAO_LEITO.getIndice());
						String descricaoEnfermaria = arquivoExcelEntidade.getValorDaCelulaString(contLinha, ParametrosArquivoCenso.INDICE_COLUNA_DESCRICAO_ENFERMARIA.getIndice());
						String status = arquivoExcelEntidade.getValorDaCelulaString(contLinha, ParametrosArquivoCenso.INDICE_COLUNA_STATUS.getIndice());
						String sexo = arquivoExcelEntidade.getValorDaCelulaString(contLinha, ParametrosArquivoCenso.INDICE_COLUNA_SEXO.getIndice());
												
						paginaWeb.selecionarItemSelect(driver, IdentificadoresPaginaWebSIRESP.ID_LEITOS_FILTRO_ESPECIALIDADE.getTextoIdentificador(), especialidade);
						paginaWeb.selecionarItemSelect(driver, IdentificadoresPaginaWebSIRESP.ID_LEITOS_FILTRO_STATUS.getTextoIdentificador(), status);
						paginaWeb.selecionarItemSelect(driver, IdentificadoresPaginaWebSIRESP.ID_LEITOS_FILTRO_SEXO.getTextoIdentificador(), sexo);
						
						paginaWeb.limparInputText(driver, IdentificadoresPaginaWebSIRESP.ID_LEITOS_FILTRO_DESCRICAO.getTextoIdentificador());
						paginaWeb.preencherInputText(driver, IdentificadoresPaginaWebSIRESP.ID_LEITOS_FILTRO_DESCRICAO.getTextoIdentificador(), descricaoLeito);
						
						paginaWeb.clicarBotaoSubmit(driver, IdentificadoresPaginaWebSIRESP.ID_LEITOS_BOTAO_BUSCAR.getTextoIdentificador(), "id");
						
						//é necessário verificar a tabela resultante, visto que o mesmo leito pode aparecer mais de uma vez, diferenciando-os pela coluna enfermaria
						
						try {
							Thread.sleep(2000);
						} catch (InterruptedException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
						
						ArrayList<ArrayList<String>> tabelaCenso = paginaWeb.obterTable(driver, IdentificadoresPaginaWebSIRESP.ID_TABELA_CENSO.getTextoIdentificador());
						List<WebElement> submits = paginaWeb.obterSubmits(driver, IdentificadoresPaginaWebSIRESP.CLASS_NAME_CADEADO.getTextoIdentificador());
						
						if(tabelaCenso != null)
						{
							ArrayList<LinhaCensoLeitos> tabelaCensoLeitos = new ArrayList();
							
							//montando a tabela de dados eliminando a primeira linha de cabeçalho e a última linha de total de registros
							for(int linha = 0; linha < submits.size(); linha++)
							{
								LinhaCensoLeitos linhaCenso = new LinhaCensoLeitos();
								linhaCenso.setLinha(tabelaCenso.get(linha + 1));
								linhaCenso.setSubmit(submits.get(linha));	
								
								tabelaCensoLeitos.add(linhaCenso);
							}
								
//							for(ArrayList<String> linha : tabelaCenso)
//							{
//								for(String celula : linha)
//									System.out.println("|" + celula);
//								System.out.println("\n");
//							}
							
							for(LinhaCensoLeitos linha : tabelaCensoLeitos)
							{
								if(linha.getLinha().get(IdentificadoresPaginaWebSIRESP.NUM_COLUNA_TABELA_CENSO_DESCRICAO_ENFERMARIA.getIndice()).equals(descricaoEnfermaria) && 
										linha.getLinha().get(IdentificadoresPaginaWebSIRESP.NUM_COLUNA_TABELA_CENSO_DESCRICAO_LEITO.getIndice()).equals(descricaoLeito))
								{
									int tentativas = 0;
									boolean executado = false;
									
									while(tentativas < 5 && !executado)
									{
										try
										{
											linha.getSubmit().click();
											executado = true;
										}catch(Exception e)
										{
											try {
												Thread.sleep(500);
											} catch (InterruptedException e1) {
												// TODO Auto-generated catch block
												e1.printStackTrace();
											}
											executado = false;
										}
										tentativas++;
									}
										
									
									try {
										Thread.sleep(5000);
									} catch (InterruptedException e) {
										// TODO Auto-generated catch block
										e.printStackTrace();
									}
									
									motivoDoBloqueio = paginaWeb.obterValorSelecionadoDoSelect(driver, IdentificadoresPaginaWebSIRESP.ID_LEITOS_MOTIVO_BLOQUEIO.getTextoIdentificador());
									justificativaDoBloqueio = paginaWeb.obterTextoInputText(driver, IdentificadoresPaginaWebSIRESP.ID_LEITOS_JUSTIFICATIVA_BLOQUEIO.getTextoIdentificador());
									
									System.out.println("Especialidade: " + especialidade);
									System.out.println("Enfermaria: " + descricaoEnfermaria);
									System.out.println("Leito: " + descricaoLeito);
									System.out.println("Motivo do Bloqueio: " + motivoDoBloqueio);
									System.out.println("Justificativa: " + justificativaDoBloqueio);
									System.out.println("----------------------------");								
									
								}
							}
						}
						else
						{
							System.out.println("Especialidade: " + especialidade);
							System.out.println("Enfermaria: " + descricaoEnfermaria);
							System.out.println("Leito: " + descricaoLeito);
							System.out.println("Motivo do Bloqueio: " + "Desbloqueado");
							System.out.println("Justificativa: " + "");
							System.out.println("----------------------------");
							
							motivoDoBloqueio = "DESBLOQUEADO";
							justificativaDoBloqueio = "";
						}
						
						if(motivoDoBloqueio.equals(IdentificadoresPaginaWebSIRESP.MOTIVO_BLOQUEIO_ISOLAMENTO.getTextoIdentificador()))
						{
							motivoDoBloqueio = "I";
							justificativaDoBloqueio = "";
						}
						else if(motivoDoBloqueio.equals(IdentificadoresPaginaWebSIRESP.MOTIVO_BLOQUEIO_AGUARDANDO_PACIENTE.getTextoIdentificador()))
						{
							motivoDoBloqueio = "AP";
						}
						else if(motivoDoBloqueio.equals(IdentificadoresPaginaWebSIRESP.MOTIVO_BLOQUEIO_PROJETO_DE_CIRURGIAS_ELETIVAS.getTextoIdentificador()))
						{
							justificativaDoBloqueio = motivoDoBloqueio;
							motivoDoBloqueio = "CE";
						}
						else if(motivoDoBloqueio.equals(IdentificadoresPaginaWebSIRESP.MOTIVO_BLOQUEIO_OUTROS.getTextoIdentificador()))
						{
							motivoDoBloqueio = "O";
						}
						
						celulas.add(new CelulaExcel(contLinha, ParametrosArquivoCenso.INDICE_COLUNA_MOTIVO_DO_BLOQUEIO.getIndice(), motivoDoBloqueio, "String"));
						celulas.add(new CelulaExcel(contLinha, ParametrosArquivoCenso.INDICE_COLUNA_JUSTIFICATIVA_DO_BLOQUEIO.getIndice(), justificativaDoBloqueio, "String"));
					}

				}
				
				arquivoExcelEntidade.gravarDadosEmCelula(0, celulas);
			}
			
			arquivoExcelEntidade.fecharArquivo();
		}
		
		return "";
	}
	
	private String transferirArquivos(ArrayList<EntidadeLeito> entidades)
	{
		
		for(EntidadeLeito entidade : entidades)	
		{
			Pasta pasta = new Pasta(pastaDestinoArquivos, true);
			
			String pastaEntidade = pastaDestinoArquivos + "\\" + entidade.getNomePasta() + " " + anoCompetencia;
			
			pasta = new Pasta(pastaEntidade, true);
			
			pastaEntidade = pastaEntidade + "\\" + meses.getMeses().get(mesCompetencia - 1).getMesNumero() + " " + meses.getMeses().get(mesCompetencia - 1).getMesDescricao() + " " + anoCompetencia;
			
			pasta = new Pasta(pastaEntidade, true);
			
			if(!pastaPrint.equals(""))
			{
				pastaEntidade = pastaEntidade + "\\" + pastaPrint;
				
				pasta = new Pasta(pastaEntidade, true);
			}
			
			Arquivo arquivoOrigemXLS = new Arquivo(pastaDownloads, entidade.getArquivoBaixadoXLS());
			arquivoOrigemXLS.mover(pastaEntidade + "\\" + entidade.getArquivoBaixadoXLS());
			
			Arquivo arquivoOrigemXLSX = new Arquivo(pastaDownloads, entidade.getArquivoBaixadoXLSX());
			arquivoOrigemXLSX.mover(pastaEntidade + "\\" + entidade.getArquivoBaixadoXLSX());	
			
			System.out.println("Arquivo movido: " + entidade.getArquivoBaixadoXLSX());
		}
		
		return "";
	}
	
	private String consolidarArquivoZero(ArrayList<EntidadeLeito> entidades)
	{
		colunasComFormulasNoArquivoCenso = colunasComFormulaNoArquivoCenso();
		
		for(EntidadeLeito entidade : entidades)	
		{
			System.out.println("Início da consolidação: " + entidade.getNomeSIRESP());
			
			String pastaEntidade = pastaDestinoArquivos + "\\" + entidade.getNomePasta() + " " + anoCompetencia + "\\" + meses.getMeses().get(mesCompetencia - 1).getMesNumero() + " " + 
									meses.getMeses().get(mesCompetencia - 1).getMesDescricao() + " " + anoCompetencia;
			
			//montando o nome do arquivo zero (consolidado)
			String arquivoZero;
			
			if(entidade.getNomePasta().charAt(0) >= '0' && entidade.getNomePasta().charAt(0) <= '9')
				arquivoZero = "0" + entidade.getNomePasta().substring(1) + " censos " + meses.getMeses().get(mesCompetencia - 1).getMesDescricao() + " " + anoCompetencia + ".xlsx";
			else
				arquivoZero = "0 " + entidade.getNomePasta() + " censos " + meses.getMeses().get(mesCompetencia - 1).getMesDescricao() + " " + anoCompetencia + ".xlsx";
			
			consolidarArquivoZeroDaEntidade(entidade, pastaEntidade, arquivoZero);
			
			System.out.println("Fim da consolidação: " + entidade.getNomeSIRESP());
		}
		
		return "";
	}
	
	private String consolidarArquivoZeroDaEntidade(EntidadeLeito entidade, String pastaEntidade, String arquivoZero)
	{
		
		AcoesArquivoExcel arquivoConsolidado = new AcoesArquivoExcel(pastaEntidade + "\\" + arquivoZero, ParametrosArquivoCenso.LINHA_INICIAL_ARQUIVO_CENSO.getIndice());
		arquivoConsolidado.abrirPlanilha(ParametrosArquivoCenso.NOME_PLANILHA_CENSO.getDescricao(), ParametrosArquivoCenso.LINHA_INICIAL_ARQUIVO_CENSO.getIndice());
		
		ArrayList<LocalDate> datasProcessadas = new ArrayList();
		
		//int primeiraLinhaVaziaArquivoCenso = arquivoConsolidado.getPrimeiraLinhaVazia();
		int ultimaLinhaPreenchidaDoArquivoCenso = arquivoConsolidado.getUlimtaLinhaPreenchidaEmUmaColuna(ParametrosArquivoCenso.LINHA_INICIAL_ARQUIVO_CENSO.getIndice(), ParametrosArquivoCenso.INDICE_COLUNA_DATA_RELATORIO.getIndice());
		System.out.println("Última Linha preenchida: " + (ultimaLinhaPreenchidaDoArquivoCenso + 1));
		
		int linhaCenso;
		
		if(ultimaLinhaPreenchidaDoArquivoCenso != ParametrosArquivoCenso.LINHA_INICIAL_ARQUIVO_CENSO.getIndice() - 1)
		{
			for(linhaCenso = ParametrosArquivoCenso.LINHA_INICIAL_ARQUIVO_CENSO.getIndice(); linhaCenso < ultimaLinhaPreenchidaDoArquivoCenso; linhaCenso++)
			{
				LocalDate data = arquivoConsolidado.getValorDaCelulaDate(linhaCenso, ParametrosArquivoCenso.INDICE_COLUNA_DATA_RELATORIO.getIndice());
				
				if(data != null && !datasProcessadas.contains(data))
				{
					//System.out.println(data.getDayOfMonth() + "/" + data.getMonthValue() + "/" + data.getYear());
					datasProcessadas.add(data);
				}
			}
			linhaCenso++;
		}
		else
			linhaCenso = ultimaLinhaPreenchidaDoArquivoCenso + 1;
		
		Pasta pastaCensoEntidade = new Pasta(pastaEntidade, false);
				
		ArrayList<String> arquivosXLSX = pastaCensoEntidade.listaArquivos(".xlsx");
		
		for(String arquivoXLSX : arquivosXLSX)
		{
			if(!arquivoXLSX.startsWith("0"))
			{
				AcoesArquivoExcel arquivoDiario = new AcoesArquivoExcel(pastaEntidade + "\\" + arquivoXLSX, ParametrosArquivoCenso.LINHA_INICIAL_ARQUIVO_SIRESP.getIndice());
				int primeiraLinhaVaziaArquivoDiario = arquivoDiario.getUltimaLinhaPreenchida();
				
				LocalDate dataCensoDiario = null;
				
				dataCensoDiario = arquivoDiario.getValorDaCelulaDate(ParametrosArquivoCenso.LINHA_DATA_HORA_RELATORIO_CENSO_DIARIO_FORMATADO.getIndice(), ParametrosArquivoCenso.COLUNA_DATA_HORA_RELATORIO_CENSO_DIARIO_FORMATADO.getIndice());
							
				//System.out.println(dataCensoDiario.getDayOfMonth() + "/" + dataCensoDiario.getMonthValue() + "/" + dataCensoDiario.getYear());
				
							
				if(!datasProcessadas.contains(dataCensoDiario))
				{
					datasProcessadas.add(dataCensoDiario);
					
					//System.out.println("Início do preenchimento da linha: " + linhaCenso + " Primeira linha vazia do arquivo diário: " + primeiraLinhaVaziaArquivoDiario);
					//preenchendo a linha do diário

					
					ArrayList<CelulaExcel> celulas = new ArrayList();
					for(int linhaDiario = ParametrosArquivoCenso.LINHA_INICIAL_ARQUIVO_SIRESP.getIndice(); linhaDiario < primeiraLinhaVaziaArquivoDiario; linhaDiario++)
					{
						//preenchendo até a coluna do motivo do bloqueio
						//arquivoConsolidado.copiarFormatoEntreLinhas(linhaCenso - 1, linhaCenso);
						//System.out.println("Colunas do arquivo diário");
						
						for(int coluna = 0; coluna <= ParametrosArquivoCenso.INDICE_COLUNA_ANALISE_DO_DERAC.getIndice(); coluna++)
						{
							//System.out.println(primeiraLinhaVaziaArquivoDiario + " Censo: " + linhaCenso + ", Diário: " + linhaDiario + ", Coluna: " + coluna);
							//arquivoConsolidado.copiarFormatoEntreLinhas(linhaCenso - 1, linhaCenso);
							
							if(arquivoDiario.ehCelulaVazia(linhaDiario, coluna))
							{
								celulas.add(new CelulaExcel(linhaCenso, coluna, "", "String"));
							}
							else
							{
								//System.out.println(ParametrosArquivoCenso.poIdUnico(coluna).getDescricao() + " " + ParametrosArquivoCenso.poIdUnico(coluna).getTipo());
								
								if(ParametrosArquivoCenso.poIdUnico(coluna).getTipo().equals("String"))
								{
									if(arquivoDiario.ehCelulaComString(linhaDiario, coluna))
									{
										if(arquivoDiario.getValorDaCelulaString(linhaDiario, coluna).matches("^\\d+$") && arquivoDiario.getValorDaCelulaString(linhaDiario, coluna).length() < 9)
											celulas.add(new CelulaExcel(linhaCenso, coluna, Integer.parseInt(arquivoDiario.getValorDaCelulaString(linhaDiario, coluna)), "String"));
										else
											celulas.add(new CelulaExcel(linhaCenso, coluna, arquivoDiario.getValorDaCelulaString(linhaDiario, coluna), "String"));
									}
									else
									{
										if(arquivoDiario.getValorDaCelulaComoString(linhaDiario, coluna, "").length() < 9)
											celulas.add(new CelulaExcel(linhaCenso, coluna, Integer.toString(arquivoDiario.getValorDaCelulaInt(linhaDiario, coluna)), "String"));
										else
											celulas.add(new CelulaExcel(linhaCenso, coluna, arquivoDiario.getValorDaCelulaComoString(linhaDiario, coluna, ""), "String"));
									}
								}
								else if(ParametrosArquivoCenso.poIdUnico(coluna).getTipo().equals("Int"))
									celulas.add(new CelulaExcel(linhaCenso, coluna, Integer.valueOf(arquivoDiario.getValorDaCelulaInt(linhaDiario, coluna)), "String"));
								else if(ParametrosArquivoCenso.poIdUnico(coluna).getTipo().equals("Date"))
								{
									celulas.add(new CelulaExcel(linhaCenso, coluna, arquivoDiario.getValorDaCelulaDate(linhaDiario, coluna), "Date"));
								}
						
							}
						}
							
						//System.out.println("Demais colunas sem fórmula");
						//celulas.add(new CelulaExcel(linhaCenso, ParametrosArquivoCenso.INDICE_COLUNA_MUNICIPIO_DE_ORIGEM_DO_PACIENTE.getIndice(), "", "String"));
						//celulas.add(new CelulaExcel(linhaCenso, ParametrosArquivoCenso.INDICE_COLUNA_ANALISE_DO_DERAC.getIndice(), "", "String"));
						celulas.add(new CelulaExcel(linhaCenso, ParametrosArquivoCenso.INDICE_COLUNA_DATA_RELATORIO.getIndice(), dataCensoDiario, "Date"));
						celulas.add(new CelulaExcel(linhaCenso, ParametrosArquivoCenso.INDICE_COLUNA_UNIDADE.getIndice(), entidade.getNomeSIRESP(), "String"));
						
						
						
						//System.out.println("Colunas com fórmula");
						
						
						linhaCenso++;
					}
					
					
//					if(linhaCenso != ParametrosArquivoCenso.LINHA_INICIAL_ARQUIVO_CENSO.getIndice() + 1)
//						arquivoConsolidado.copiarFormatoEntreLinhas(linhaCenso - 1, linhaCenso);
					
					arquivoConsolidado.gravarDadosEmCelula(ParametrosArquivoCenso.NOME_PLANILHA_CENSO.getDescricao(), celulas, true, true, ParametrosArquivoCenso.LINHA_INICIAL_ARQUIVO_CENSO.getIndice(), colunasComFormulasNoArquivoCenso);
					
					arquivoConsolidado.formatarColuna(ParametrosArquivoCenso.NOME_PLANILHA_CENSO.getDescricao(), ParametrosArquivoCenso.LINHA_INICIAL_ARQUIVO_CENSO.getIndice(), ParametrosArquivoCenso.INDICE_COLUNA_DATA_NASCIMENTO.getIndice(), "Date");
					arquivoConsolidado.formatarColuna(ParametrosArquivoCenso.NOME_PLANILHA_CENSO.getDescricao(), ParametrosArquivoCenso.LINHA_INICIAL_ARQUIVO_CENSO.getIndice(), ParametrosArquivoCenso.INDICE_COLUNA_DATA_DE_INTERNACAO.getIndice(), "Date");
					arquivoConsolidado.forcarCalculos();
					
					atualizarPlanilhaDeControleMacro(entidade.getNomePasta(), arquivoXLSX);
					
					//arquivoConsolidado.copiarFormulas(linhaCenso - 1, colunasComFormulasNoArquivoCenso);
					
					//System.out.println("Fim do preenchimento da linha: " + linhaCenso);
				}
			}
		}
	
		return "";
	}
	
	private String atualizarPlanilhaDeControleMacro(String nomePasta, String nomeArquivo)
	{
		String nomeArquivoCenso = pastaDestinoArquivos + "\\" + ParametrosArquivoMacroCensoPlanilhaControle.NOME_ARQUIVO.getDescricao();
		
		AcoesArquivoExcel arquivoCenso = new AcoesArquivoExcel(nomeArquivoCenso, ParametrosArquivoMacroCensoPlanilhaControle.LINHA_INICIAL_ARQUIVO.getIndice());
		int primeiraLinhaArquivoDiario = ParametrosArquivoMacroCensoPlanilhaControle.LINHA_INICIAL_ARQUIVO.getIndice();
		
		String nomeEnum = ParametrosArquivoMacroCensoPlanilhaControle.TEXTO_INDICE_COLUNA.getDescricao() + nomePasta.replaceAll(" ", "_");
		
		int coluna = ParametrosArquivoMacroCensoPlanilhaControle.valueOf(nomeEnum).getIndice();
		arquivoCenso.abrirPlanilha(ParametrosArquivoMacroCensoPlanilhaControle.NOME_PLANILHA.getDescricao(), 0);
		
		int ultimaLinhaPreenchidaNaColuna = arquivoCenso.getUlimtaLinhaPreenchidaEmUmaColuna(primeiraLinhaArquivoDiario, coluna);
		
		int linha = primeiraLinhaArquivoDiario;
		
		while(linha <= ultimaLinhaPreenchidaNaColuna && !arquivoCenso.getValorDaCelulaString(linha, coluna).equals(nomeArquivo))
			linha++;
		
		if(linha > ultimaLinhaPreenchidaNaColuna)
		{
			ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
			celulas.add(new CelulaExcel(linha, coluna, nomeArquivo, "String"));
			
			arquivoCenso.gravarDadosEmCelula(ParametrosArquivoMacroCensoPlanilhaControle.NOME_PLANILHA.getDescricao(), celulas, false, false, 0, null);
		}
		
		return "";
	}
	
	private ArrayList<Integer> colunasComFormulaNoArquivoCenso()
	{
		ArrayList<Integer> colunas = new ArrayList();
		
		for(int coluna = ParametrosArquivoCenso.INDICE_COLUNA_TIPO_DE_LEITO_3.getIndice(); coluna <= ParametrosArquivoCenso.INDICE_COLUNA_TIPO_DE_LEITO_2.getIndice(); coluna++)
			if(coluna != ParametrosArquivoCenso.INDICE_COLUNA_UNIDADE.getIndice())
				colunas.add(coluna);
		
		return colunas;
	}
	
}
