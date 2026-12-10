package com.mecreis.exception;
public class NaoEncontradoException extends RuntimeException { public NaoEncontradoException(String recurso){super(recurso+" não encontrado.");} }
