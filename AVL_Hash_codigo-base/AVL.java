import java.util.Comparator;
import java.util.NoSuchElementException;

/**
 * Árvore binária de busca balanceada AVL. Herda da ABB a pesquisa, o percurso e
 * a medição;
 * a inserção e a remoção reaproveitam os métodos da ABB e rebalanceiam cada
 * subárvore
 * no retorno da recursão.
 */
public class AVL<K, V> extends ABB<K, V> {

	/**
	 * Construtor da classe.
	 * Cria uma árvore AVL vazia que organiza os elementos pela ordem natural das
	 * chaves.
	 */
	public AVL() {
		super();
	}

	/**
	 * Construtor da classe.
	 * Cria uma árvore AVL vazia.
	 * 
	 * @param comparador o comparador a ser utilizado para organizar os elementos da
	 *                   árvore.
	 */
	public AVL(Comparator<K> comparador) {
		super(comparador);
	}

	/**
	 * Retorna, em ordem crescente de chave, os itens cujas chaves estão entre inicio e fim
	 * (inclusive). Só visita as subárvores que podem conter chaves do intervalo.
	 *
	 * @param inicio menor chave do intervalo.
	 * @param fim    maior chave do intervalo.
	 * @return lista com os itens do intervalo.
	 * @throws IllegalArgumentException caso inicio seja maior que fim.
	 */
	public Lista<V> recortar(K inicio, K fim) {
		iniciarMedicao();
		try {
			if (comparar(inicio, fim) > 0) {
				throw new IllegalArgumentException("A chave inicial não pode ser maior que a chave final.");
			}
			Lista<V> recorte = new Lista<>();
			recortar(raiz, inicio, fim, recorte);
			return recorte;
		} finally {
			finalizarMedicao();
		}
	}

	private void recortar(No<K, V> raizArvore, K inicio, K fim, Lista<V> recorte) {
		if (raizArvore == null) {
			return;
		}
		int compInicio = comparar(inicio, raizArvore.getChave());
		int compFim = comparar(fim, raizArvore.getChave());

		if (compInicio < 0) {
			recortar(raizArvore.getEsquerda(), inicio, fim, recorte); // pode haver chaves do intervalo à esquerda
		}
		if (compInicio <= 0 && compFim >= 0) {
			recorte.inserirFinal(raizArvore.getItem());
		}
		if (compFim > 0) {
			recortar(raizArvore.getDireita(), inicio, fim, recorte); // pode haver chaves do intervalo à direita
		}
	}

	/**
	 * Retorna o item de menor chave maior ou igual à chave informada (função teto),
	 * percorrendo um único caminho a partir da raiz.
	 * 
	 * @param chave chave de referência.
	 * @return o item de menor chave maior ou igual a chave.
	 * @throws java.util.NoSuchElementException caso todas as chaves da árvore sejam
	 *                                          menores do que chave.
	 */
	public V teto(K chave) {
		iniciarMedicao();
		try {
			No<K, V> atual = raiz;
			No<K, V> candidato = null; // menor chave >= procurada vista até agora

			while (atual != null) {
				int comparacao = comparar(chave, atual.getChave());

				if (comparacao == 0) {
					return atual.getItem(); // chave igual: é o teto
				} else if (comparacao < 0) {
					candidato = atual; // chave do nó é maior: serve, mas pode ter menor à esquerda
					atual = atual.getEsquerda();
				} else {
					atual = atual.getDireita(); // chave do nó é menor: não serve, procura à direita
				}
			}

			if (candidato == null) {
				throw new NoSuchElementException("Todas as chaves da árvore são menores do que a chave informada.");
			}
			return candidato.getItem();
		} finally {
			finalizarMedicao();
		}
	}

	/*
	 * Por que balancear em todos os nós do caminho, e não só na raiz?
	 * A inserção (ou remoção) muda a altura de todos os nós do caminho entre a raiz
	 * e o ponto
	 * em que o nó entrou (ou saiu). Qualquer um desses nós pode ter ficado com
	 * fator 2 ou -2.
	 * Como a ABB devolve a raiz de cada subárvore na volta da recursão, chamamos
	 * balancear
	 * em cada uma delas: assim cada nó do caminho, de baixo para cima, recalcula a
	 * altura
	 * e é rotacionado se precisar. Olhar só a raiz deixaria desbalanceamentos lá
	 * embaixo.
	 */
	@Override
	protected No<K, V> inserir(No<K, V> raizArvore, K chave, V item) {
		No<K, V> raizAtualizada = super.inserir(raizArvore, chave, item);
		return balancear(raizAtualizada);
	}

	@Override
	protected No<K, V> removerNoAntecessor(No<K, V> itemRetirar, No<K, V> raizArvore) {
		No<K, V> raizAtualizada = super.removerNoAntecessor(itemRetirar, raizArvore);
		return balancear(raizAtualizada);
	}

	@Override
	protected No<K, V> remover(No<K, V> raizArvore, K chaveRemover) {
		No<K, V> raizAtualizada = super.remover(raizArvore, chaveRemover);
		return balancear(raizAtualizada);
	}

	private No<K, V> balancear(No<K, V> raizArvore) {

		if (raizArvore == null) {
			return null; // subárvore vazia: nada a balancear
		}

		raizArvore.setAltura();
		int fatorRaiz = raizArvore.getFatorBalanceamento();

		if (fatorRaiz == 2) {
			// pesada à esquerda
			int fatorFilhoEsquerdo = raizArvore.getEsquerda().getFatorBalanceamento();
			if (fatorFilhoEsquerdo == -1) {
				// sinais trocados (+ e -): rotação dupla, primeiro à esquerda no filho
				raizArvore.setEsquerda(rotacionarEsquerda(raizArvore.getEsquerda()));
			}
			return rotacionarDireita(raizArvore);
		} else if (fatorRaiz == -2) {
			// pesada à direita
			int fatorFilhoDireito = raizArvore.getDireita().getFatorBalanceamento();
			if (fatorFilhoDireito == 1) {
				// sinais trocados (- e +): rotação dupla, primeiro à direita no filho
				raizArvore.setDireita(rotacionarDireita(raizArvore.getDireita()));
			}
			return rotacionarEsquerda(raizArvore);
		} else {
			return raizArvore; // já está balanceada (a altura foi atualizada acima)
		}
	}

	private No<K, V> rotacionarDireita(No<K, V> p) {
		No<K, V> u = p.getEsquerda(); // o filho esquerdo vai subir
		p.setEsquerda(u.getDireita()); // o filho direito de u passa para a esquerda de p
		u.setDireita(p); // p desce para a direita de u

		p.setAltura(); // primeiro p, que agora está embaixo
		u.setAltura(); // depois u, a nova raiz
		return u;
	}

	private No<K, V> rotacionarEsquerda(No<K, V> p) {
		No<K, V> z = p.getDireita(); // o filho direito vai subir
		p.setDireita(z.getEsquerda()); // o filho esquerdo de z passa para a direita de p
		z.setEsquerda(p); // p desce para a esquerda de z

		p.setAltura(); // primeiro p, que agora está embaixo
		z.setAltura(); // depois z, a nova raiz
		return z;
	}
}
