package com.JCobol.JVB;

import com.JCobol.JVB.generator.JavaGenerator;
import com.JCobol.JVB.parser.CobolParseService;
import com.JCobol.JVB.parser.CobolProgram;
import org.springframework.stereotype.Service;

@Service
public class ReverseConverterService {

    private final CobolParseService parser;
    private final JavaGenerator generator;

    public ReverseConverterService(CobolParseService parser, JavaGenerator generator) {
        this.parser = parser;
        this.generator = generator;
    }

    public String convert(String source) {
        CobolProgram program = parser.parse(source);
        return generator.generate(program);
    }
}
