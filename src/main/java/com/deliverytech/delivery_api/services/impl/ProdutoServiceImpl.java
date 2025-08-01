package com.deliverytech.delivery_api.services.impl;

import com.deliverytech.delivery_api.dto.ProdutoRequestDTO;
import com.deliverytech.delivery_api.dto.ProdutoResponseDTO;
import com.deliverytech.delivery_api.entity.Produto;
import com.deliverytech.delivery_api.entity.Restaurante;
import com.deliverytech.delivery_api.exception.BusinessException;
import com.deliverytech.delivery_api.exception.EntityNotFoundException;
import com.deliverytech.delivery_api.repository.ProdutoRepository;
import com.deliverytech.delivery_api.repository.RestauranteRepository;
import com.deliverytech.delivery_api.services.ProdutoService;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class ProdutoServiceImpl implements ProdutoService {
    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private RestauranteRepository restauranteRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public ProdutoResponseDTO cadastrar(ProdutoRequestDTO dto) {
        // Converter DTO para entidade
        Produto produto = modelMapper.map(dto, Produto.class);
        produto.setRestaurante(restauranteRepository.findById(dto.getRestauranteId()).get());
        // Salvar cliente
        Produto produtoSalvo = produtoRepository.save(produto);
        // Retornar DTO de resposta
        return modelMapper.map(produtoSalvo, ProdutoResponseDTO.class);
    }

    @Override
    public ProdutoResponseDTO buscarPorId(Long id) {
        // Buscar produto por ID
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado: " + id));
        // Converter entidade para DTO
        return modelMapper.map(produto, ProdutoResponseDTO.class);
    }

    // Em ProdutoServiceImpl.java - VERSÃO CORRIGIDA
@Override
public ProdutoResponseDTO atualizar(Long id, ProdutoRequestDTO dto) {
    // Garante que o produto que se deseja atualizar existe
    Produto produtoExistente = produtoRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Produto não encontrado com o ID: " + id));

    // Garante que o restaurante ao qual se deseja associar o produto existe
    Restaurante restaurante = restauranteRepository.findById(dto.getRestauranteId())
            .orElseThrow(() -> new EntityNotFoundException("Restaurante não encontrado com o ID: " + dto.getRestauranteId()));

    // Usa ModelMapper para atualizar os campos do DTO
    modelMapper.map(dto, produtoExistente);
    
    // Associa a entidade completa do restaurante
    produtoExistente.setRestaurante(restaurante);

    // A disponibilidade (produtoExistente.isDisponivel()) NÃO é alterada aqui.
    
    Produto produtoAtualizado = produtoRepository.save(produtoExistente);
    return modelMapper.map(produtoAtualizado, ProdutoResponseDTO.class);
}

    @Override
    public ProdutoResponseDTO ativarDesativarProduto(Long id) {
        // Buscar produto existente
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado: " + id));
        // Inverter disponibilidade do produto
        produto.setDisponivel(!produto.getDisponivel());
        // Salvar produto atualizado
        Produto produtoAtualizado = produtoRepository.save(produto);
        // Retornar DTO de resposta
        return modelMapper.map(produtoAtualizado, ProdutoResponseDTO.class);
    }

    @Override
    public ProdutoResponseDTO buscarPorNome(String nome) {
        // Buscar produto por nome
        Produto produto = produtoRepository.findByNome(nome);
        if(!produto.getDisponivel()){
            throw new BusinessException ("Produto indisponível: " + nome);
        }
        // else if (produto == null) {
        //         throw new BusinessException("Produto não encontrado: " + nome);
        // }
        // Converter entidade para DTO
        return modelMapper.map(produto, ProdutoResponseDTO.class);
    }

    @Override
    public List<ProdutoResponseDTO> buscarPorRestaurante(Long restauranteId) {
        // Buscar produtos por restaurante ID
        List<Produto> produtos = produtoRepository.findByRestauranteId(restauranteId);
        if (produtos.isEmpty() || produtos.stream().noneMatch(Produto::getDisponivel)) {
            throw new BusinessException("Nenhum produto encontrado para o restaurante ID: " + restauranteId);
        }
        // Converter lista de entidades para lista de DTOs
        return produtos.stream()
                .filter(Produto::getDisponivel) // Filtrar apenas produtos disponíveis
                .map(produto -> modelMapper.map(produto, ProdutoResponseDTO.class))
                .toList();
    }

    @Override
    public List<ProdutoResponseDTO> buscarPorCategoria(String categoria) {
        // Buscar produtos por categoria
        List<Produto> produtos = produtoRepository.findByCategoria(categoria);
        if (produtos.isEmpty()) {
            throw new BusinessException("Nenhum produto encontrado para a categoria: " + categoria);
        }
        // Converter lista de entidades para lista de DTOs
        return produtos.stream()
                .map(produto -> modelMapper.map(produto, ProdutoResponseDTO.class))
                .toList();
    }

    @Override
    public List<ProdutoResponseDTO> buscarPorPreco(BigDecimal precoMinimo, BigDecimal precoMaximo) {
        // Buscar produtos por faixa de preço
        List<Produto> produtos = produtoRepository.findByPrecoLessThanEqual(precoMaximo);
        if (produtos.isEmpty()) {
            throw new BusinessException("Nenhum produto encontrado na faixa de preço: " + precoMinimo + " a " + precoMaximo);
        }
        // Converter lista de entidades para lista de DTOs
        return produtos.stream()
                .filter(produto -> produto.getPreco().compareTo(precoMinimo) >= 0)
                .map(produto -> modelMapper.map(produto, ProdutoResponseDTO.class))
                .toList();
    }

    @Override
    public List<ProdutoResponseDTO> buscarTodosProdutos() {
        // Buscar todos os produtos
        List<Produto> produtos = produtoRepository.findAll();
        if (produtos.isEmpty()) {
            throw new BusinessException("Nenhum produto encontrado");
        }
        // Converter lista de entidades para lista de DTOs
        return produtos.stream()
                .map(produto -> modelMapper.map(produto, ProdutoResponseDTO.class))
                .toList();
    }
    //buscar produtos com preço menor ou igual a um valor específico
    @Override
    public List<ProdutoResponseDTO> buscarPorPrecoMenorOuIgual(BigDecimal valor) {
        // Buscar produtos com preço menor ou igual ao valor especificado
        List<Produto> produtos = produtoRepository.findByPrecoLessThanEqual(valor);
        if (produtos.isEmpty()) {
            throw new BusinessException("Nenhum produto encontrado com preço menor ou igual a: " + valor);
        }
        // Converter lista de entidades para lista de DTOs
        return produtos.stream()
                .map(produto -> modelMapper.map(produto, ProdutoResponseDTO.class))
                .toList();
    }
}