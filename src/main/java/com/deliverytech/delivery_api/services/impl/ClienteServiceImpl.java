package com.deliverytech.delivery_api.services.impl;

import com.deliverytech.delivery_api.dto.ClienteRequestDTO;
import com.deliverytech.delivery_api.dto.ClienteResponseDTO;
import com.deliverytech.delivery_api.entity.Cliente;
import com.deliverytech.delivery_api.exception.BusinessException;
import com.deliverytech.delivery_api.repository.ClienteRepository;
import com.deliverytech.delivery_api.services.ClienteService;
import jakarta.persistence.EntityNotFoundException; // Usando a exceção padrão do JPA
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
// Garante que todos os métodos públicos sejam transacionais.
@Transactional 
public class ClienteServiceImpl implements ClienteService {

    // Dependências são 'final' para garantir imutabilidade.
    private final ClienteRepository clienteRepository;
    private final ModelMapper modelMapper;

    // Injeção de dependência via construtor (prática recomendada).
    public ClienteServiceImpl(ClienteRepository clienteRepository, ModelMapper modelMapper) {
        this.clienteRepository = clienteRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public ClienteResponseDTO cadastrar(ClienteRequestDTO dto) {
        // A exceção para regra de negócio permanece BusinessException.
        if (clienteRepository.existsByEmail(dto.getEmail())) {
            throw new BusinessException("Email já cadastrado: " + dto.getEmail());
        }

        Cliente cliente = modelMapper.map(dto, Cliente.class);
        cliente.setAtivo(true); // Regra de negócio: todo novo cliente é ativo.
        
        Cliente clienteSalvo = clienteRepository.save(cliente);
        
        return modelMapper.map(clienteSalvo, ClienteResponseDTO.class);
    }

    @Override
    public ClienteResponseDTO atualizar(Long id, ClienteRequestDTO dto) {
        Cliente clienteExistente = clienteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado com o ID: " + id));

        // ModelMapper atualiza a entidade existente com os dados do DTO.
        // É mais limpo e menos propenso a erros do que fazer sets manuais.
        modelMapper.map(dto, clienteExistente);

        Cliente clienteAtualizado = clienteRepository.save(clienteExistente);

        return modelMapper.map(clienteAtualizado, ClienteResponseDTO.class);
    }

    @Override
    public ClienteResponseDTO ativarDesativarCliente(Long id) {
        Cliente clienteExistente = clienteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado com o ID: " + id));

        clienteExistente.setAtivo(!clienteExistente.getAtivo());
        
        Cliente clienteAtualizado = clienteRepository.save(clienteExistente);
        
        return modelMapper.map(clienteAtualizado, ClienteResponseDTO.class);
    }
    
    // Anotação opcional para otimizar transações que são apenas de leitura.
    @Override
    @Transactional(readOnly = true) 
    public ClienteResponseDTO buscarPorId(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado com o ID: " + id));

        return modelMapper.map(cliente, ClienteResponseDTO.class);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ClienteResponseDTO buscarPorEmail(String email) {
        // Supõe que o método no repositório retorna um Optional<Cliente>
        Cliente cliente = clienteRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado com o email: " + email));

        return modelMapper.map(cliente, ClienteResponseDTO.class);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> listarAtivos() {
        List<Cliente> clientesAtivos = clienteRepository.findByAtivoTrue();
        
        return clientesAtivos.stream()
                .map(cliente -> modelMapper.map(cliente, ClienteResponseDTO.class))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> buscarPorNome(String nome) {
        List<Cliente> clientes = clienteRepository.findByNomeContainingIgnoreCase(nome);

        return clientes.stream()
                .map(cliente -> modelMapper.map(cliente, ClienteResponseDTO.class))
                .toList();
    }
}