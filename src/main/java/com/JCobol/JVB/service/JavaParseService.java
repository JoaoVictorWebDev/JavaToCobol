package com.JCobol.JVB.service;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import org.springframework.stereotype.Service;

@Service
public class JavaParseService {

    public CompilationUnit parse(String source) {
        return StaticJavaParser.parse(source);
    }
}
