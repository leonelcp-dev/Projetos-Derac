package modulos;

import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.swing.JDialog;
import javax.swing.JOptionPane;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import dadosGerais.IdentificadoresPaginaWebSIRESP;
import dadosGerais.MesesFormatados;
import dadosGerais.ParametrosArquivoCenso;
import dadosGerais.ParametrosArquivoFilasNominais;
import interacao_externa.AcoesArquivoExcel;
import interacao_externa.AcoesGeraisPaginaWeb;
import interacao_externa.ConversaoHMTL_XLSX;
import interacao_externa.AcoesGeraisPaginaWeb.OpenStrategy;
import modelosDados.CelulaExcel;
import modelosDados.ElementoSelecao;
import modelosDados.EntidadeCDRNaoRegulada;
import modelosDados.EntidadeLeito;
import modelosDados.LinhaCensoLeitos;
import tratamentoDeArquivos.Arquivo;
import tratamentoDeArquivos.Pasta;
import utils.Utils;

public class FilaNominalCDRNaoRegulada {
	
	private int mesCompetencia;
	private int anoCompetencia;
	private String pastaDestinoArquivos;
	private String pastaDownloads;
	private MesesFormatados meses;	
	private DateTimeFormatter formatoDataPasta;
	LocalDate dataProcessamento;
	String dataFormatadaPasta;
	boolean execucaoSequencial;
	
	public FilaNominalCDRNaoRegulada()
	{
		pastaDestinoArquivos = null;
		pastaDownloads = null;
		
		execucaoSequencial = false;
	}
	
	public FilaNominalCDRNaoRegulada(String pastaDestinoArquivos, String pastaDownloads)
	{
		this.pastaDestinoArquivos = pastaDestinoArquivos;
		this.pastaDownloads = pastaDownloads;
		
		execucaoSequencial = true;
	}
	

	public String baixarFilaCDR(WebDriver driver)
	{			
		formatoDataPasta = DateTimeFormatter.ofPattern("dd.MM.yyyy");
				
		AcoesGeraisPaginaWeb paginaWeb = new AcoesGeraisPaginaWeb();
		
		ArrayList<String> opcoes = new ArrayList<>();
		opcoes.add("Agendamento");
		opcoes.add("Cadastro Demanda por Recurso");
		
		dataProcessamento = LocalDate.now();
		mesCompetencia = dataProcessamento.getMonthValue();
		anoCompetencia = dataProcessamento.getYear();
		
		dataFormatadaPasta = dataProcessamento.format(formatoDataPasta);
		
		System.out.println(dataFormatadaPasta);
		
		//definindo a formatação dos meses para permitir que seja possível criar a estrutura das pastas
		meses = new MesesFormatados();
		
		if(pastaDestinoArquivos == null)
			pastaDestinoArquivos = JOptionPane.showInputDialog(null, "Insira o caminho completo da pasta onde se encontram os dados das filas nominais", "Pasta de Destino dos Arquivos", JOptionPane.QUESTION_MESSAGE).trim();
		
		if(pastaDownloads == null)
			pastaDownloads = JOptionPane.showInputDialog(null, "Insira o caminho completo da pasta onde os downloads são salvos", "Pasta de Download", JOptionPane.QUESTION_MESSAGE).trim();
		
	
		//definindo entidades para o censo de leitos
		ArrayList<EntidadeCDRNaoRegulada> entidades = lerEntidades(pastaDestinoArquivos + "\\unidadesambulatoriais.csv");
		
		driver.get("https://www.siresp.saude.sp.gov.br/principal.php");
		
		try {
			Thread.sleep(2000);
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		paginaWeb.trocarFrame(driver, IdentificadoresPaginaWebSIRESP.ID_FRAME_MENU.getTextoIdentificador());
		paginaWeb.trocarFrame(driver, IdentificadoresPaginaWebSIRESP.ID_FRAME_COMPONENTES.getTextoIdentificador());
		ArrayList<ElementoSelecao> listaUnidadeRadio = paginaWeb.getListaDeOpcoesRadioPorName(driver, IdentificadoresPaginaWebSIRESP.ID_AMBULATORIAL_RADIO_UNIDADES.getTextoIdentificador());
		
		HashMap<String, String> elementosRadioUnidades = new HashMap<String, String>();
		
		for(ElementoSelecao elemento : listaUnidadeRadio)
		{
			String cnes = elemento.getText().substring(0, 7);
			String value = elemento.getValue();
			
			int posicaoPerfilDeAcesso = elemento.getText().indexOf(" - Administrador Unidade Reg");
			
			if(posicaoPerfilDeAcesso > 0)
			{
				String composicaoCNESNomeUnidade = elemento.getText().substring(0, posicaoPerfilDeAcesso);
				elementosRadioUnidades.put(composicaoCNESNomeUnidade, value);
				
				//System.out.println("CNES: " + cnes + "| Value: " + value + "| Composição: " + composicaoCNESNomeUnidade + "|");
			}
			else
			{
				posicaoPerfilDeAcesso = elemento.getText().indexOf(" - Agendador Reg");
				
				if(posicaoPerfilDeAcesso > 0)
				{
					String composicaoCNESNomeUnidade = elemento.getText().substring(0, posicaoPerfilDeAcesso);
					elementosRadioUnidades.put(composicaoCNESNomeUnidade, value);
				}
				else
				{
					posicaoPerfilDeAcesso = elemento.getText().indexOf(" - Atendente");
					
					if(posicaoPerfilDeAcesso > 0)
					{
						String composicaoCNESNomeUnidade = elemento.getText().substring(0, posicaoPerfilDeAcesso);
						elementosRadioUnidades.put(composicaoCNESNomeUnidade, value);
					}
				}
			}

		}
		
		
		for(EntidadeCDRNaoRegulada entidade : entidades)
		{
			driver.get("https://www.siresp.saude.sp.gov.br/principal.php");
			
			
			String value = elementosRadioUnidades.get(entidade.getCNES() + " - " + entidade.getNomeUnidadeSIRESP());
			//System.out.println(value);
			
			
			if(value != null)
			{
				paginaWeb.trocarFrame(driver, IdentificadoresPaginaWebSIRESP.ID_FRAME_MENU.getTextoIdentificador());		
			
				boolean visivel;
				do
				{

					paginaWeb.trocarFrame(driver, IdentificadoresPaginaWebSIRESP.ID_FRAME_COMPONENTES.getTextoIdentificador());
					
					boolean unidadeEncontrada = paginaWeb.clicarRadioInputByValue(driver, value);
					
					paginaWeb.clicarBotaoSubmit(driver, IdentificadoresPaginaWebSIRESP.ID_AMBULATORIAL_BOTAO_OK_ESCOLHER_UNIDADE.getTextoIdentificador(), "id");
					
					try {
						Thread.sleep(1000);
					} catch (InterruptedException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					
					//buscando arquivos e baixando
					paginaWeb.voltarAoTopoDaPagina(driver);
				

					//visivel = paginaWeb.clicarMenuUL(driver, IdentificadoresPaginaWebSIRESP.ID_FRAME_MENU.getTextoIdentificador(), IdentificadoresPaginaWebSIRESP.ID_MENU.getTextoIdentificador(), opcoes);
				
					visivel = paginaWeb.clicarMenuUL(driver, 1, IdentificadoresPaginaWebSIRESP.ID_FRAME_MENU.getTextoIdentificador(), IdentificadoresPaginaWebSIRESP.ID_MENU.getTextoIdentificador(), opcoes, OpenStrategy.HOVER);
				}while(!visivel);
				
				paginaWeb.trocarFrame(driver, IdentificadoresPaginaWebSIRESP.ID_FRAME_COMPONENTES.getTextoIdentificador());
				
				try {
					Thread.sleep(1000);
				} catch (InterruptedException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				
				paginaWeb.clicarElementoPeloId(driver, IdentificadoresPaginaWebSIRESP.ID_AMBULATORIAL_CDR_ABA_LISTAR.getTextoIdentificador());
				
				baixarArquivos(driver, paginaWeb, entidade);
				
			}
			else
			{
				System.out.println("Unidade não encontrada: " + entidade.getCNES() + " - " + entidade.getUnidade() + "(" + entidade.getDistrito() + ")");
				
				JOptionPane optionPane = new JOptionPane("Unidade não encontrada: " + entidade.getCNES() + " - " + entidade.getUnidade() + "(" + entidade.getDistrito() + ")" + ".\r\n Avise a equipe da CDIDR sobre a ocorrência.", JOptionPane.INFORMATION_MESSAGE);
				JDialog dialog = optionPane.createDialog("Aviso");
				dialog.setModal(false); // não bloqueia
				dialog.setVisible(true);
				
				//JOptionPane.showMessageDialog(null, "Unidade não encontrada: " + entidade.getCNES() + " - " + entidade.getExecutante() + ".\r\n Pressione OK para continuar e avise a equipe da CDIDR sobre a ocorrência.");
			}

		}
		
		if(!execucaoSequencial)
			JOptionPane.showMessageDialog(null, "Processamento concluído com sucesso!");
		
		return "";	
	}
	
	private ArrayList<EntidadeCDRNaoRegulada> lerEntidades(String nomeArquivo)
	{
		ArrayList<EntidadeCDRNaoRegulada> entidades = new ArrayList();
		
        try (Reader reader = new FileReader(nomeArquivo);
             CSVParser csvParser = new CSVParser(reader, CSVFormat.Builder.create(CSVFormat.DEFAULT).setDelimiter(";").setHeader().setSkipHeaderRecord(true).build())) {

            // Itera sobre cada linha do arquivo CSV
            for (CSVRecord registro : csvParser) {
                // Acessa os valores pelos nomes dos cabeçalhos
                String cnes = registro.get("CNES");
                String unidade = registro.get("Unidade");
                String distrito = registro.get("Distrito");
                String nomeUnidadeSIRESP = registro.get("Nome SIRESP");
                
                entidades.add(new EntidadeCDRNaoRegulada(cnes, unidade, distrito, nomeUnidadeSIRESP));
            }
            
            return entidades;

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
	}
	
	private String baixarArquivos(WebDriver driver, AcoesGeraisPaginaWeb paginaWeb, EntidadeCDRNaoRegulada entidade) 
	{
		Pasta pastaOrigem = new Pasta(pastaDownloads, false);
		String ultimoRecente = pastaOrigem.arquivoRecentementeModificado();
		
		String[] tiposDeBusca = new String[2];
		tiposDeBusca[0] = "Consulta";
		tiposDeBusca[1] = "Exame";
		
		for(int i = 0; i < tiposDeBusca.length; i++)
		{
			verificarExistenciaDeArquivosEApagar(entidade, tiposDeBusca[i]);
			
			paginaWeb.selecionarItemSelect(driver, IdentificadoresPaginaWebSIRESP.ID_AMBULATORIAL_CDR_FILTRO_TIPO_CONSULTA_EXAME.getTextoIdentificador(), tiposDeBusca[i]);
			
			paginaWeb.clicarBotaoSubmit(driver, IdentificadoresPaginaWebSIRESP.NAME_AMBULATORIAL_CDR_BOTAO_DOWNLOAD.getTextoIdentificador(), "name");
			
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
			}while(arquivoMaisRecente.equals(ultimoRecente) || !arquivoMaisRecente.endsWith(ParametrosArquivoFilasNominais.EXTENSAO_ARQUIVO_CDR.getDescricao()));
			
			Arquivo arquivo = new Arquivo(pastaDownloads, arquivoMaisRecente);
			arquivo.renomear(entidade.getUnidade() + " - " + tiposDeBusca[i].toUpperCase() + " " + arquivoMaisRecente);
			
			transferirArquivos(entidade, tiposDeBusca[i], arquivo);
			
			ultimoRecente = pastaOrigem.arquivoRecentementeModificado();
		}
		

		return "";
	}
	
	private String transferirArquivos(EntidadeCDRNaoRegulada entidade, String tipoDeBusca, Arquivo arquivo)
	{
		
		Pasta pasta = new Pasta(pastaDestinoArquivos, true);
			
		String pastaEntidade = pastaDestinoArquivos + "\\" + anoCompetencia;
		pasta = new Pasta(pastaEntidade, true);
			
		pastaEntidade = pastaEntidade + "\\" + meses.getMeses().get(mesCompetencia - 1).getMesNumero() + " " + meses.getMeses().get(mesCompetencia - 1).getMesDescricao() + " " + anoCompetencia;
		pasta = new Pasta(pastaEntidade, true);
		
		pastaEntidade = pastaEntidade + "\\" + dataFormatadaPasta;
		pasta = new Pasta(pastaEntidade, true);
		
		pastaEntidade = pastaEntidade + "\\" + entidade.getDistrito();
		pasta = new Pasta(pastaEntidade, true);
		
		pastaEntidade = pastaEntidade + "\\" + tipoDeBusca.toUpperCase();
		pasta = new Pasta(pastaEntidade, true);
			
		arquivo.mover(pastaEntidade + "\\" + arquivo.getNomeDoArquivo());
			
				
		return "";
	}
	
	private String verificarExistenciaDeArquivosEApagar(EntidadeCDRNaoRegulada entidade, String tipoDeBusca)
	{
		
		Pasta pasta = new Pasta(pastaDestinoArquivos, true);
			
		String pastaEntidade = pastaDestinoArquivos + "\\" + anoCompetencia;
			
		pastaEntidade = pastaEntidade + "\\" + meses.getMeses().get(mesCompetencia - 1).getMesNumero() + " " + meses.getMeses().get(mesCompetencia - 1).getMesDescricao() + " " + anoCompetencia;
		
		pastaEntidade = pastaEntidade + "\\" + dataFormatadaPasta;
		
		pastaEntidade = pastaEntidade + "\\" + entidade.getDistrito();
		
		pastaEntidade = pastaEntidade + "\\" + tipoDeBusca.toUpperCase();
		
		Utils.removerArquivosPrefixo(pastaEntidade, entidade.getUnidade());
				
		return "";
	}
	
}
