package com.JCobol.JVB;

import com.JCobol.JVB.generator.CobolGenerator;
import com.JCobol.JVB.service.JavaParseService;
import com.github.javaparser.ast.CompilationUnit;
import org.springframework.stereotype.Service;

@Service
public class ConverterService {

    private final JavaParseService parser;
    private final CobolGenerator generator;

    public ConverterService(JavaParseService parser, CobolGenerator generator) {
        this.parser = parser;
        this.generator = generator;
    }

    public String convert(String source) {

        CompilationUnit unit = parser.parse(source);

        return generator.generate(unit);
    }
}
