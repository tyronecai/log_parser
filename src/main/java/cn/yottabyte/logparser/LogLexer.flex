package cn.yottabyte.logparser;

import java_cup.runtime.*;
import java.util.*;
import java.io.*;

%%

%public
%class LogLexer
%unicode
%column
%line
%standalone

%{

private String currentLine;

private String printJson(String time, String level, String module, String message) {
    return String.format(
        "{\"time\":\"%s\",\"level\":\"%s\",\"module\":\"%s\",\"message\":\"%s\"}%n",
        time, level, module, message
    );
}

%}


DATE_TIME = [0-9]{4}-[0-9]{2}-[0-9]{2}[ \t]+[0-9]{2}:[0-9]{2}:[0-9]{2}
LEVEL     = (INFO|ERROR|WARN|DEBUG|TRACE)
MODULE    = \[[A-Za-z0-9_\-]+\]
MESSAGE   = [^\n]*


%%

<YYINITIAL> {
  {DATE_TIME}[ \t]+{LEVEL}[ \t]+{MODULE}[ \t]+{MESSAGE} {
      currentLine = yytext();
      String[] parts = currentLine.split("[ \t]+", 4);
      String time = parts[0] + " " + parts[1];
      String level = parts[2];
      int modStart = currentLine.indexOf('[');
      int modEnd = currentLine.indexOf(']');
      String module = currentLine.substring(modStart + 1, modEnd);
      String message = currentLine.substring(modEnd + 1).trim();

      printJson(time, level, module, message);
  }

  \n { /* 忽略换行 */ }
  .  { /* 忽略其他字符 */ }
}
