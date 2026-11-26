package Controladores;

import Modelos.*;
import Sql.*;
import Utilidades.*;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.security.MessageDigest;
import java.io.StringReader;
import java.io.StringWriter;
import java.net.URLEncoder;
import com.google.gson.Gson;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.sql.DataSource;
import Modelos.Frente;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Image;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;

/**
 * CONTROLADOR PRINCIPAL DEL SISTEMA
 *
 * Este controlador maneja todas las funcionalidades del sistema de gestiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n
 * empresarial organizadas por mÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³dulos segÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Âºn el rol del usuario: - AutenticaciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n
 * y autorizaciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n - MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³dulo de ContadurÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â­a - MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³dulo de AdministraciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n - MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³dulo de
 * Ventas - MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³dulo de Compras - MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³dulo de Gerencia de ProducciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n
 */
@Controller
public class AuthController {

    // ==================== INICIALIZACIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN DE DAOs ====================
    // Objetos de acceso a datos para todas las entidades del sistema
    private final NotaVentaDAO notaVentaDAO = new NotaVentaDAO();
    private final InventarioDAO inventarioDAO = new InventarioDAO();
    private final ProduccionDAO produccionDAO = new ProduccionDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final UsersDAO usersDAO = new UsersDAO();
    private final ConcreterasDAO concreterasDAO = new ConcreterasDAO();
    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final ReportesDAO reportesDAO = new ReportesDAO();
    private final MantenimientosDAO mantenimientoDAO = new MantenimientosDAO();
    private final MantenimientoOperativoDAO mantenimientoOperativoDAO = new MantenimientoOperativoDAO();
    private final PagoDAO pagoDAO = new PagoDAO();
    private final OrdenCompraDAO ordenCompraDAO = new OrdenCompraDAO();
    private final ProveedorDAO proveedorDAO = new ProveedorDAO();
    private final MaterialDAO materialDAO = new MaterialDAO();
    private final FrentesDAO frenteDAO = new FrentesDAO();
    private final TransportistaDAO transportistaDAO = new TransportistaDAO();
    private final RemisionDAO remisionDAO = new RemisionDAO();
    private final CronogramaProduccionDAO cronogramaProduccionDAO = new CronogramaProduccionDAO();
    private final LaboratorioAprobacionDAO laboratorioAprobacionDAO = new LaboratorioAprobacionDAO();
    private final ProduccionWorkflowService produccionWorkflowService = new ProduccionWorkflowService();
    private final NotaSuministroDAO notaSuministroDAO = new NotaSuministroDAO();
    private final PersonalExpedienteDAO personalExpedienteDAO = new PersonalExpedienteDAO();
    private final PrecioFormulaConfigDAO precioFormulaConfigDAO = new PrecioFormulaConfigDAO();
    private final FacturaService facturaService = new FacturaService(notaVentaDAO);
    private final Conexion conexion = new Conexion();
    private static final BaseColor PDF_BLUE = new BaseColor(23, 59, 102);
    private static final String PDF_EMPRESA_BLOQUE =
            "SASVK S.A DE C.V\n"
            + "RFC:\n"
            + "DIRECCION:\n"
            + "TEL:\n"
            + "CORREO SASVK@SASVK.COM";
    private static final String PDF_CONDICIONES_PAGO =
            "CONDICIONES DE PAGO\n"
            + "1. El pago debera verse reflejado en bancos con minimo 24hrs. de anticipacion previas al suministro. Si no\n"
            + "   se cuenta con saldo suficiente, el pedido sera cancelado.\n"
            + "2. Antes de realizar cualquier pago, es importante solicitar la siguiente informacion con su ejecutivo\n"
            + "   comercial:\n"
            + "   2.1. Numero de cliente (previamente dado de alta en sistema).\n"
            + "   2.2. Asegurarse de disponibilidad de planta directamente con su asesor y/o a pedidos; confirmacion\n"
            + "        de pedido.\n"
            + "   2.3. Confirmar datos para el deposito, cheque y/o transferencia (# de cuenta, referencia bancaria).\n"
            + "3. Importante: cualquier pago debe ser a nombre de SASVK-FORJA S.A. DE C.V.\n"
            + "4. Toda cancelacion de servicio sin anticipacion causara recargos por un 25% sobre el importe del mismo\n"
            + "   pedido.";
    private static final String PDF_CONDICIONES_SUMINISTRO =
            "Condiciones Suministro\n"
            + "* Todos los permisos y licencias correspondientes para el suministro de materiales es\n"
            + "  responsabilidad del cliente, este deberia realizar toda la tramitologia o permisos ante las\n"
            + "  autoridades competentes para los bloqueos de avenidas, permisos de libranza en caso de\n"
            + "  requerirse, control ambiental (ruidos, cuando aplique), etc.\n"
            + "* El cliente, antes de solicitar el suministro a nuestra empresa, se obliga a tener el area de\n"
            + "  colocacion preparada y liberada.\n"
            + "* El cliente dispone de 30 min. para la recepcion del concreto a partir de la llegada de este a\n"
            + "  obra, despues de este lapso la empresa no se responsabiliza de las caracteristicas\n"
            + "  (revenimiento, resistencia, etc.) del producto.\n"
            + "Contacto:\n"
            + "Victor Manuel Samano Arias\n"
            + "victor.samano@allcorporates.com\n"
            + "Cel. 5620450333\n"
            + "SASVK-FORJA\n"
            + "Director General";
    private static final String PDF_CONDICIONES_EXTRA =
            "*** Los costos del servicio ya incluyen IVA.\n"
            + "***Todos nuestros concretos se elaboran de acuerdo con la Norma Mexicana NMX-155 en vigor***\n"
            + "Vigencia de la cotizacion es de 2 meses partir de la fecha cotizada. Aplica al proyecto negociado el\n"
            + "Impuesto al Valor Agregado (IVA), este sera por cuenta del cliente quedando pendiente cualquier ajuste\n"
            + "y/o servicios que no sean los cotizados en este documento. Estos precios son aplicables\n"
            + "exclusivamente en la obra referida en esta cotizacion.";

    // ==================== MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œDULO DE AUTENTICACIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN ====================
    /**
     * CONTROLADOR DE AUTENTICACIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN Funciones: - Manejo del login y logout del
     * sistema - ValidaciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n de credenciales de usuario - RedirecciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n segÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Âºn el
     * rol del usuario - GestiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n de sesiones
     */
    /**
     * Muestra la pÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡gina principal de login del sistema Redirige automÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡ticamente
     * si ya existe una sesiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n activa
     */
    @GetMapping("/")
    public String mostrarIndex(Model model,
            @RequestParam(name = "error", required = false) String error,
            @RequestParam(name = "logout", required = false) String logout,
            HttpServletRequest request) {

        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("usuario") != null) {
            return determinarRedireccion(session);
        }

        if (error != null) {
            model.addAttribute("error", "Credenciales incorrectas");
        }
        if (logout != null) {
            model.addAttribute("mensaje", "SesiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n cerrada correctamente");
        }

        return "index";
    }

    @GetMapping("/index.htm")
    public String mostrarIndexCompat(Model model,
            @RequestParam(name = "error", required = false) String error,
            @RequestParam(name = "logout", required = false) String logout,
            HttpServletRequest request) {
        return mostrarIndex(model, error, logout, request);
    }

    @GetMapping("/login")
    public String loginLegacyGet(
            @RequestParam(name = "error", required = false) String error,
            @RequestParam(name = "logout", required = false) String logout,
            HttpServletRequest request,
            Model model) {
        return mostrarIndex(model, error, logout, request);
    }

    /**
     * Procesa el formulario de login y autentica al usuario Valida credenciales
     * y crea sesiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n si son correctas
     */
    @PostMapping("/autenticar")
    public String procesarLogin(@RequestParam("username") String username,
            @RequestParam("password") String password,
            HttpServletRequest request,
            Model model) {

        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            model.addAttribute("error", "Todos los campos son obligatorios");
            return "index";
        }

        Usuario usuario = usuarioDAO.autenticar(username, password);
        if (usuario == null) {
            model.addAttribute("error", "Usuario o contraseÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â±a invÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡lidos");
            return "index";
        }

        HttpSession session = request.getSession();
        session.setAttribute("usuario", usuario);
        return determinarRedireccion(session);
    }

    @PostMapping("/login")
    public String loginLegacyPost(@RequestParam("username") String username,
            @RequestParam("password") String password,
            HttpServletRequest request,
            Model model) {
        return procesarLogin(username, password, request, model);
    }

    /**
     * Cierra la sesiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n del usuario y redirige al login
     */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/?logout";
    }

    /**
     * Determina la pÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡gina de destino segÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Âºn el rol del usuario
     */
    private String determinarRedireccion(HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/";
        }

        switch (usuario.getRol().toUpperCase()) {
            case "ADMIN":
                return "redirect:/app?m=admin_biia";
            case "VENTA":
                return "redirect:/app?m=venta_clientes";
            case "LABORATORIO":
                return "redirect:/app?m=laboratorio_formulas";
            case "CONTADURIA":
                return "redirect:/app?m=contaduria_concreteras";
            case "ADMINISTRACION":
                return "redirect:/app?m=contaduria_concreteras";
            case "COMPRADOR":
                return "redirect:/app?m=comprador_ordenes";
            case "GERENTE_PRODUCCION":
            case "GERENTE":
                return "redirect:/app?m=gerente_dosificacion";
            default:
                return "redirect:/?error=rol_no_valido";
        }
    }

    @GetMapping("/app")
    public String abrirContenedorSesion(@RequestParam(name = "m", required = false, defaultValue = "home") String modulo,
            HttpSession session,
            Model model,
            HttpServletResponse response) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/";
        }
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        String rutaModulo = resolverRutaModulo(usuario.getRol(), modulo);
        if (rutaModulo.contains("?")) {
            rutaModulo = rutaModulo + "&embed=1";
        } else {
            rutaModulo = rutaModulo + "?embed=1";
        }
        model.addAttribute("moduleRoute", rutaModulo);
        model.addAttribute("activeModule", modulo);
        model.addAttribute("usuario", usuario);
        return "common/session_container";
    }

    private String resolverRutaModulo(String rol, String modulo) {
        String r = rol != null ? rol.toUpperCase() : "";
        switch (r) {
            case "ADMIN":
                switch (modulo) {
                    case "admin_dashboard": return "/admin/dashboard";
                    case "admin_pedidos": return "/admin/pedidos";
                    case "admin_clientes": return "/admin/clientes";
                    case "admin_usuarios": return "/admin/usuarios";
                    case "admin_concreteras": return "/admin/concreteras";
                    case "admin_reportes": return "/admin/reportes";
                    case "admin_facturar": return "/admin/notaVenta";
                    case "admin_mantenimiento": return "/admin/mantenimiento";
                    case "admin_carga_diesel": return "/admin/mantenimiento";
                    case "admin_notaventa": return "/admin/notaVenta";
                    case "admin_inventarios": return "/admin/inventarios";
                    case "admin_produccion": return "/admin/produccion";
                    case "admin_flota": return "/admin/mantenimiento";
                    case "admin_rh": return "/admin/usuarios";
                    case "admin_biia": return "/admin/reportes";
                    case "admin_control_agregados": return "/admin/reportes";
                    case "admin_rbac": return "/admin/usuarios";
                    // VENTA
                    case "venta_dashboard": return "/venta/dashboard";
                    case "venta_clientes": return "/venta/clientes";
                    case "venta_notaventa": return "/venta/notaVenta";
                    case "venta_formulas_precios_venta": return "/venta/clientes";
                    case "venta_formulas_precios": return "/venta/clientes";
                    case "venta_pagos": return "/venta/pagos";
                    case "venta_ventas": return "/venta/ventas";
                    case "venta_facturar": return "/venta/facturar";
                    case "venta_contratos": return "/venta/clientes";
                    case "venta_crm": return "/venta/clientes";
                    case "venta_portal": return "/venta/clientes";
                    // CONTADURIA
                    case "contaduria_dashboard": return "/contaduria/dashboard";
                    case "contaduria_concreteras": return "/contaduria/concreteras";
                    case "contaduria_inventarios": return "/contaduria/inventarios";
                    case "contaduria_agregados": return "/contaduria/inventarios";
                    case "contaduria_formulas_precios": return "/contaduria/dashboard";
                    case "contaduria_notaventa": return "/contaduria/notaVenta";
                    case "contaduria_facturar": return "/contaduria/facturar";
                    case "contaduria_personal": return "/contaduria/personal";
                    case "contaduria_mantenimientos": return "/contaduria/mantenimientos";
                    case "contaduria_carga_diesel": return "/contaduria/mantenimientos";
                    case "contaduria_consumo": return "/contaduria/consumo_inv";
                    case "contaduria_control_agregados": return "/contaduria/consumo_inv";
                    case "contaduria_adminconta": return "/contaduria/dashboard";
                    case "contaduria_expedientes": return "/contaduria/personal";
                    case "contaduria_finanzas": return "/contaduria/dashboard";
                    case "contaduria_presupuesto": return "/contaduria/dashboard";
                    // COMPRADOR
                    case "comprador_ordenes": return "/comprador/ordenes_compra";
                    case "comprador_recepcion": return "/comprador/recepcion_ordenes";
                    case "comprador_inventario": return "/comprador/inventarios";
                    case "comprador_consumo": return "/comprador/consumo_inventario";
                    case "comprador_flujo": return "/comprador/ordenes_compra";
                    // LABORATORIO
                    case "laboratorio_slump": return "/laboratorio/formulas";
                    case "laboratorio_muestras": return "/laboratorio/pruebas";
                    case "laboratorio_noconformidad": return "/laboratorio/pruebas";
                    case "laboratorio_formulas": return "/laboratorio/formulas";
                    case "laboratorio_pruebas": return "/laboratorio/pruebas";
                    // GERENTE
                    case "gerente_dashboard": return "/gerente/dashboard";
                    case "gerente_cronograma": return "/gerente/dashboard";
                    case "gerente_surtido": return "/gerente/dashboard";
                    case "gerente_entradas": return "/gerente/dosificacion";
                    case "gerente_dosificacion": return "/gerente/dosificacion";
                    case "gerente_inventario": return "/gerente/inventario";
                    case "gerente_personal": return "/gerente/personal";
                    case "gerente_remisiones": return "/gerente/remisiones";
                    case "gerente_unidades": return "/gerente/unidades";
                    case "gerente_miconcretera": return "/gerente/miconcretera";
                    case "mod_inventario_mp": return "/modulos/inventario-mp";
                    case "mod_admin_conta": return "/modulos/admin-contabilidad";
                    case "mod_personal": return "/modulos/gestion-personal";
                    case "mod_logistica": return "/venta/clientes";
                    case "logistica_despacho": return "/modulos/logistica-ventas";
                    case "logistica_pod": return "/modulos/logistica-ventas";
                    case "logistica_devoluciones": return "/modulos/logistica-ventas";
                    case "logistica_telemetria": return "/modulos/logistica-ventas";
                    case "mod_facturacion": return "/modulos/facturacion";
                    default: return "/admin/clientes";
                }
            case "VENTA":
                switch (modulo) {
                    case "venta_dashboard": return "/venta/dashboard";
                    case "venta_clientes": return "/venta/clientes";
                    case "venta_notaventa": return "/venta/notaVenta";
                    case "venta_formulas_precios": return "/venta/clientes";
                    case "venta_pagos": return "/venta/pagos";
                    case "venta_ventas": return "/venta/ventas";
                    case "venta_facturar": return "/venta/facturar";
                    case "venta_contratos": return "/venta/clientes";
                    case "venta_crm": return "/venta/clientes";
                    case "venta_portal": return "/venta/clientes";
                    case "mod_logistica": return "/modulos/logistica-ventas";
                    case "logistica_despacho": return "/modulos/logistica-ventas";
                    case "logistica_pod": return "/modulos/logistica-ventas";
                    case "logistica_devoluciones": return "/modulos/logistica-ventas";
                    case "logistica_telemetria": return "/modulos/logistica-ventas";
                    case "mod_facturacion": return "/modulos/facturacion";
                    default: return "/venta/clientes";
                }
            case "CONTADURIA":
                switch (modulo) {
                    case "venta_notaventa": return "/venta/notaVenta";
                    case "contaduria_dashboard": return "/contaduria/dashboard";
                    case "contaduria_concreteras": return "/contaduria/concreteras";
                    case "contaduria_inventarios": return "/contaduria/inventarios";
                    case "contaduria_agregados": return "/contaduria/inventarios";
                    case "contaduria_formulas_precios": return "/contaduria/dashboard";
                    case "contaduria_notaventa": return "/contaduria/notaVenta";
                    case "contaduria_facturar": return "/contaduria/facturar";
                    case "contaduria_personal": return "/contaduria/personal";
                    case "contaduria_mantenimientos": return "/contaduria/mantenimientos";
                    case "contaduria_carga_diesel": return "/contaduria/mantenimientos";
                    case "contaduria_consumo": return "/contaduria/consumo_inv";
                    case "contaduria_control_agregados": return "/contaduria/consumo_inv";
                    case "contaduria_adminconta": return "/contaduria/dashboard";
                    case "contaduria_expedientes": return "/contaduria/personal";
                    case "contaduria_finanzas": return "/contaduria/dashboard";
                    case "contaduria_presupuesto": return "/contaduria/dashboard";
                    case "admin_mantenimiento": return "/admin/mantenimiento";
                    case "admin_carga_diesel": return "/admin/mantenimiento";
                    case "venta_formulas_precios_venta": return "/venta/clientes";
                    case "gerente_cronograma": return "/gerente/dashboard";
                    case "gerente_entradas": return "/gerente/dosificacion";
                    case "mod_admin_conta": return "/modulos/admin-contabilidad";
                    case "mod_personal": return "/modulos/gestion-personal";
                    case "mod_facturacion": return "/modulos/facturacion";
                    default: return "/contaduria/concreteras";
                }
            case "ADMINISTRACION":
                switch (modulo) {
                    case "venta_notaventa": return "/venta/notaVenta";
                    case "contaduria_dashboard": return "/contaduria/dashboard";
                    case "contaduria_concreteras": return "/contaduria/concreteras";
                    case "contaduria_inventarios": return "/contaduria/inventarios";
                    case "contaduria_agregados": return "/contaduria/inventarios";
                    case "contaduria_formulas_precios": return "/contaduria/dashboard";
                    case "contaduria_notaventa": return "/contaduria/notaVenta";
                    case "contaduria_facturar": return "/contaduria/facturar";
                    case "contaduria_personal": return "/contaduria/personal";
                    case "contaduria_mantenimientos": return "/admin/mantenimiento";
                    case "contaduria_carga_diesel": return "/admin/mantenimiento";
                    case "admin_mantenimiento": return "/admin/mantenimiento";
                    case "admin_carga_diesel": return "/admin/mantenimiento";
                    case "contaduria_consumo": return "/contaduria/consumo_inv";
                    case "contaduria_control_agregados": return "/contaduria/consumo_inv";
                    case "contaduria_adminconta": return "/contaduria/dashboard";
                    case "contaduria_expedientes": return "/contaduria/personal";
                    case "contaduria_finanzas": return "/contaduria/dashboard";
                    case "contaduria_presupuesto": return "/contaduria/dashboard";
                    case "venta_formulas_precios_venta": return "/venta/clientes";
                    case "gerente_cronograma": return "/gerente/dashboard";
                    case "mod_admin_conta": return "/modulos/admin-contabilidad";
                    case "mod_personal": return "/modulos/gestion-personal";
                    case "mod_facturacion": return "/modulos/facturacion";
                    default: return "/contaduria/concreteras";
                }
            case "COMPRADOR":
                switch (modulo) {
                    case "comprador_ordenes": return "/comprador/ordenes_compra";
                    case "comprador_recepcion": return "/comprador/recepcion_ordenes";
                    case "comprador_inventario": return "/comprador/inventarios";
                    case "comprador_consumo": return "/comprador/consumo_inventario";
                    case "comprador_flujo": return "/comprador/ordenes_compra";
                    case "mod_inventario_mp": return "/modulos/inventario-mp";
                    case "logistica_despacho": return "/modulos/logistica-ventas";
                    case "logistica_pod": return "/modulos/logistica-ventas";
                    case "logistica_devoluciones": return "/modulos/logistica-ventas";
                    case "logistica_telemetria": return "/modulos/logistica-ventas";
                    default: return "/comprador/ordenes_compra";
                }
            case "LABORATORIO":
                switch (modulo) {
                    case "laboratorio_slump": return "/laboratorio/formulas";
                    case "laboratorio_muestras": return "/laboratorio/pruebas";
                    case "laboratorio_noconformidad": return "/laboratorio/pruebas";
                    case "laboratorio_formulas": return "/laboratorio/formulas";
                    case "laboratorio_pruebas": return "/laboratorio/pruebas";
                    case "mod_inventario_mp": return "/modulos/inventario-mp";
                    default: return "/laboratorio/formulas";
                }
            case "GERENTE":
            case "GERENTE_PRODUCCION":
                switch (modulo) {
                    case "gerente_dashboard": return "/gerente/dashboard";
                    case "gerente_cronograma": return "/gerente/dashboard";
                    case "gerente_surtido": return "/gerente/dashboard";
                    case "gerente_entradas": return "/gerente/dosificacion";
                    case "gerente_dosificacion": return "/gerente/dosificacion";
                    case "gerente_inventario": return "/gerente/inventario";
                    case "gerente_personal": return "/gerente/personal";
                    case "gerente_remisiones": return "/gerente/remisiones";
                    case "gerente_unidades": return "/gerente/unidades";
                    case "gerente_miconcretera": return "/gerente/miconcretera";
                    case "logistica_despacho": return "/modulos/logistica-ventas";
                    case "logistica_pod": return "/modulos/logistica-ventas";
                    case "logistica_devoluciones": return "/modulos/logistica-ventas";
                    case "logistica_telemetria": return "/modulos/logistica-ventas";
                    case "mod_inventario_mp": return "/modulos/inventario-mp";
                    case "mod_logistica": return "/modulos/logistica-ventas";
                    default: return "/gerente/dosificacion";
                }
            default:
                return "/";
        }
    }

    @GetMapping("/modulos/inventario-mp")
    public String moduloInventarioMateriaPrima(Model model, HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "ADMIN,CONTADURIA,GERENTE_PRODUCCION,GERENTE,LABORATORIO,COMPRADOR")) {
            return "redirect:/";
        }
        int plantaId = obtenerPlantaSesion(session);
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        boolean esLaboratorio = usuario != null && "LABORATORIO".equalsIgnoreCase(usuario.getRol());
        if (esLaboratorio) {
            List<Agregado> agregados = new AgregadoDAO().obtenerPorPlanta(plantaId);
            model.addAttribute("listaAgregados", agregados);
        } else {
            List<Inventario> inventario = plantaId > 0 ? inventarioDAO.listarPorPlanta(plantaId) : inventarioDAO.listar();
            model.addAttribute("listaInventarios", inventario);
        }
        model.addAttribute("listaMateriales", materialDAO.listarTodos());
        return "modules/inventario_materia_prima";
    }

    @GetMapping("/modulos/admin-contabilidad")
    public String moduloAdministracionContabilidad(Model model, HttpSession session) {
        if (!validarSesionYRol(session, "ADMIN,CONTADURIA,ADMINISTRACION")) {
            return "redirect:/";
        }
        int plantaId = obtenerPlantaSesion(session);
        List<NotaVenta> notasAdeudo = filtrarNotasPorPlanta(notaVentaDAO.obtenerNotasConSaldoPendiente(), plantaId);
        List<Remision> remisiones = filtrarRemisionesPorPlanta(remisionDAO.obtenerTodos(), plantaId);
        model.addAttribute("notasAdeudo", notasAdeudo);
        model.addAttribute("remisiones", remisiones);
        return "modules/administracion_contabilidad";
    }

    @GetMapping("/modulos/gestion-personal")
    public String moduloGestionPersonal(Model model, HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "ADMIN,CONTADURIA,ADMINISTRACION,GERENTE_PRODUCCION,GERENTE")) {
            return "redirect:/";
        }
        int plantaId = obtenerPlantaSesion(session);
        PersonalDAO personalDAO = new PersonalDAO();
        List<Personal> lista = plantaId > 0 ? personalDAO.obtenerPorPlanta(String.valueOf(plantaId)) : personalDAO.listar();
        model.addAttribute("listaPersonal", lista);
        return "modules/gestion_personal";
    }

    @GetMapping("/modulos/logistica-ventas")
    public String moduloLogisticaVentas(Model model, HttpSession session) {
        if (!validarSesionYRol(session, "ADMIN,VENTA,GERENTE_PRODUCCION,GERENTE,COMPRADOR")) {
            return "redirect:/";
        }
        List<Pedido> pedidos = pedidoDAO.obtenerTodos();
        model.addAttribute("listaPedidos", pedidos);
        return "modules/logistica_ventas";
    }

    @GetMapping("/modulos/facturacion")
    public String moduloFacturacion(Model model, HttpSession session) {
        if (!validarSesionYRol(session, "ADMIN,VENTA,CONTADURIA,ADMINISTRACION")) {
            return "redirect:/";
        }
        int plantaId = obtenerPlantaSesion(session);
        model.addAttribute("ventasFacturables", filtrarNotasPorPlanta(notaVentaDAO.listar(), plantaId));
        return "modules/facturacion";
    }

    // ==================== MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œDULO DE CONTADURÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚ÂA ====================
    /**
     * CONTROLADORES DE CONTADURÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚ÂA Funciones: - VisualizaciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n del dashboard
     * contable - Consulta de inventarios (solo lectura) - Reportes financieros
     * - Control de estados financieros
     */
    /**
     * Dashboard principal del mÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³dulo de contadurÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â­a Muestra resumen de
     * informaciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n contable y financiera
     */
    @GetMapping("/contaduria/dashboard")
    public String mostrarDashboardConta(HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            return "redirect:/";
        }
        return "redirect:/app?m=contaduria_dashboard";
    }

    /**
     * Muestra los inventarios para consulta contable Permite visualizar stock y
     * valores para contabilizaciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n
     */
    @GetMapping("/contaduria/inventarios")
    public String mostrarInventarioConta(Model model, HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            return "redirect:/";
        }

        return "redirect:/app?m=contaduria_inventarios";
    }

    @PostMapping("/contaduria/inventarios/insertar")
    @ResponseBody
    public Map<String, Object> insertarInventario(
            @RequestParam(name = "producto", required = false) String producto,
            @RequestParam(name = "cantidad", required = false) Integer cantidad,
            @RequestParam(name = "precio", required = false) Double precio,
            @RequestParam(name = "ubicacion", required = false) String ubicacion,
            @RequestParam(name = "planta", required = false) Integer planta,
            @RequestParam(name = "descripcion", required = false) String descripcion,
            HttpSession session) {

        Map<String, Object> response = new HashMap<>();

        // 1. DepuraciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n de entrada: Ver quÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â© llega del JSP
        System.out.println("=== DEBUG INSERTAR ===");
        System.out.println("Producto: " + producto);
        System.out.println("Cantidad: " + cantidad);
        System.out.println("Precio: " + precio);
        System.out.println("Planta: " + planta);

        try {
            // 2. VerificaciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n de campos nulos (Evitar NullPointerException)
            if (producto == null || cantidad == null || planta == null) {
                response.put("success", false);
                response.put("message", "Error: Faltan datos obligatorios en la peticiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n");
                return response;
            }

            if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
                response.put("success", false);
                response.put("message", "No autorizado: SesiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n expirada o rol incorrecto");
                return response;
            }

            // 3. VerificaciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n del DAO
            if (inventarioDAO == null) {
                response.put("success", false);
                response.put("message", "Error interno: El objeto inventarioDAO es nulo en el Controller");
                return response;
            }

            Inventario inv = new Inventario();
            inv.setProducto(producto);
            inv.setCantidad(cantidad);
            inv.setPrecio(precio != null ? precio : 0.0);
            inv.setUbicacion(ubicacion != null ? ubicacion : "General");
            int plantaSesion = obtenerPlantaSesion(session);
            inv.setPlanta(plantaSesion > 0 ? plantaSesion : planta);
            inv.setDescripcion(descripcion != null ? descripcion : "");

            // 4. Intento de inserciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n
            boolean insertado = inventarioDAO.insertar(inv);

            if (insertado) {
                response.put("success", true);
                response.put("message", "ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¦ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡Insertado con ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©xito!");
            } else {
                response.put("success", false);
                response.put("message", "El DAO devolviÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³ 'false'. Revisa la consola del servidor (System.err)");
            }

        } catch (Exception e) {
            // 5. Captura del error real
            e.printStackTrace(); // Esto imprime el error en rojo en tu IDE
            response.put("success", false);
            response.put("message", "ExcepciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/contaduria/inventarios/eliminar")
    @ResponseBody
    public Map<String, Object> eliminarInventario(
            @RequestParam("id") int id,
            @RequestParam("cantidad") int cantidad,
            HttpSession session) {

        Map<String, Object> response = new HashMap<>();
        try {
            if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
                response.put("success", false);
                response.put("message", "No autorizado");
                return response;
            }

            // Usamos el nuevo mÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©todo lÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³gico
            int plantaSesion = obtenerPlantaSesion(session);
            if (plantaSesion > 0 && inventarioDAO.obtenerPorIdEnPlanta(id, Integer.valueOf(plantaSesion)) == null) {
                response.put("success", false);
                response.put("message", "El registro no pertenece a tu planta");
                return response;
            }
            boolean exito = inventarioDAO.reducirOEliminarEnPlanta(id, cantidad,
                    plantaSesion > 0 ? Integer.valueOf(plantaSesion) : null);

            response.put("success", exito);
            response.put("message", exito ? "OperaciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n realizada con ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©xito" : "Error al procesar la solicitud");

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/contaduria/inventarios/actualizar")
    @ResponseBody
    public Map<String, Object> actualizarInventario(@RequestBody Inventario inventario, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
                response.put("success", false);
                response.put("message", "No autorizado");
                return response;
            }

            int plantaSesion = obtenerPlantaSesion(session);
            if (plantaSesion > 0) {
                Inventario actual = inventarioDAO.obtenerPorIdEnPlanta(inventario.getId(), Integer.valueOf(plantaSesion));
                if (actual == null) {
                    response.put("success", false);
                    response.put("message", "El registro no pertenece a tu planta");
                    return response;
                }
                inventario.setPlanta(plantaSesion);
            }
            boolean actualizado = inventarioDAO.actualizarEnPlanta(inventario,
                    plantaSesion > 0 ? Integer.valueOf(plantaSesion) : null);

            response.put("success", actualizado);
            response.put("message", actualizado ? "Inventario actualizado correctamente" : "Error al actualizar inventario");

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            e.printStackTrace(); // Para debug
        }
        return response;
    }

    /**
     * Muestra las notas de venta para consulta contable
     */
    @GetMapping("/contaduria/notaVenta")
    public String mostrarNotasVentaConta(Model model, HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            return "redirect:/";
        }
        return "redirect:/app?m=contaduria_notaventa";
    }

    @PostMapping("/contaduria/notaVenta/eliminar")
    @ResponseBody
    public Map<String, Object> eliminarNotaVenta(@RequestBody Map<String, Object> request, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
                response.put("success", false);
                response.put("message", "No autorizado");
                return response;
            }

            // LIMPIEZA DE ID (Evita error 1.0)
            int id = limpiarEntero(request.get("id"));
            int plantaSesion = obtenerPlantaSesion(session);
            NotaVenta actual = notaVentaDAO.obtenerPorId(id);
            if (actual == null || (plantaSesion > 0 && actual.getPlantaId() != plantaSesion)) {
                response.put("success", false);
                response.put("message", "La nota no pertenece a tu planta");
                return response;
            }
            boolean eliminado = notaVentaDAO.eliminar(id);

            response.put("success", eliminado);
            response.put("message", eliminado ? "Nota eliminada" : "No se pudo eliminar");

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/contaduria/notaVenta/actualizar")
    @ResponseBody
    public Map<String, Object> actualizarNotaVenta(@RequestBody Map<String, Object> request, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
                response.put("success", false);
                response.put("message", "No autorizado");
                return response;
            }

            // 1. Limpieza de ID y Total
            int id = procesarIdNumerico(request.get("id"));
            double total = Double.parseDouble(request.get("total").toString());
            int plantaSesion = obtenerPlantaSesion(session);
            NotaVenta nv = notaVentaDAO.obtenerPorId(id);
            if (nv == null || (plantaSesion > 0 && nv.getPlantaId() != plantaSesion)) {
                response.put("success", false);
                response.put("message", "La nota no pertenece a tu planta");
                return response;
            }

            nv.setTotal(total);

            // 2. PROCESAMIENTO SEGURO DE FECHA
            // Imprimimos para debug:
            System.out.println("DEBUG: Fecha recibida del JSP: " + request.get("fecha"));

            Object fechaObj = request.get("fecha");
            if (fechaObj != null && !fechaObj.toString().trim().isEmpty()) {
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    nv.setFecha(sdf.parse(fechaObj.toString()));
                } catch (Exception e) {
                    System.out.println("Error parseando fecha, usando fecha actual.");
                    nv.setFecha(new java.util.Date());
                }
            } else {
                // SI LLEGA NULL, FORZAMOS LA FECHA DE HOY
                nv.setFecha(new java.util.Date());
                System.out.println("Aviso: Fecha venÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â­a null, se asignÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³ fecha actual del sistema.");
            }

            boolean exito = notaVentaDAO.actualizar(nv);
            response.put("success", exito);
            response.put("message", exito ? "Actualizado con ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©xito" : "Error al actualizar en BD");

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Error tÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©cnico: " + e.getMessage());
        }
        return response;
    }
// AsegÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Âºrate de tener este mÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©todo para procesar el ID correctamente

    private int procesarIdNumerico(Object valor) {
        if (valor == null || valor.toString().trim().isEmpty()) {
            return 0;
        }
        String limpia = valor.toString().split("\\.")[0];
        return Integer.parseInt(limpia.trim());
    }

    /**
     * Exporta notas de venta a PDF
     */
    @GetMapping("/contaduria/notaVenta/exportar/pdf")
    public void exportarNotasVentaPDF(HttpServletResponse response, HttpSession session) throws SQLException, IOException {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            response.sendRedirect("/");
            return;
        }
        int planta = obtenerPlantaSesion(session);
        List<NotaVenta> listaNotasVenta = filtrarNotasPorPlanta(notaVentaDAO.listar(), planta);
        List<Map<String, Object>> datos = new ArrayList<>();
        for (NotaVenta nv : listaNotasVenta) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("ID", nv.getId());
            row.put("Cliente", obtenerNombreCliente(nv.getCliente()));
            row.put("Fecha", nv.getFecha());
            row.put("Tipo pago", nvl(nv.getTipoPago()));
            row.put("Total", nv.getTotal());
            row.put("Estatus", nvl(nv.getEstatus()));
            row.put("Estado venta", nvl(nv.getEstadoVenta()));
            row.put("Planta", nv.getPlantaId());
            datos.add(row);
        }

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=notas_venta.pdf");
        new ReporteExporterPDF().exportarTablaGenerica(datos, response.getOutputStream());
    }

    /**
     * Exporta notas de venta a Excel
     */
    @GetMapping("/contaduria/notaVenta/exportar/excel")
    public void exportarNotasVentaExcel(HttpServletResponse response, HttpSession session) throws SQLException, IOException {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            response.sendRedirect("/");
            return;
        }
        int planta = obtenerPlantaSesion(session);
        List<NotaVenta> listaNotasVenta = filtrarNotasPorPlanta(notaVentaDAO.listar(), planta);

        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=notas_venta.csv");
        java.io.PrintWriter writer = response.getWriter();
        writer.println("ID,Cliente,Fecha,TipoPago,Total,Estatus,EstadoVenta,Planta");
        for (NotaVenta nv : listaNotasVenta) {
            String cliente = obtenerNombreCliente(nv.getCliente());
            writer.println(csv(nv.getId())
                    + "," + csv(cliente)
                    + "," + csv(nv.getFecha())
                    + "," + csv(nv.getTipoPago())
                    + "," + csv(nv.getTotal())
                    + "," + csv(nv.getEstatus())
                    + "," + csv(nv.getEstadoVenta())
                    + "," + csv(nv.getPlantaId()));
        }
        writer.flush();
    }

    /**
     * Muestra la vista de facturaciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n
     */
    @GetMapping("/contaduria/facturar")
    public String mostrarFacturar(Model model, HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            return "redirect:/";
        }

        return "redirect:/app?m=contaduria_facturar";
    }

//    /**
//     * Agregar nueva Nota de Facturar
//     */
//    @PostMapping("/contaduria/facturar/agregar")
//    @ResponseBody
//    public Map<String, Object> agregarFacturar(@RequestBody NotaVenta facturar, HttpSession session) {
//        Map<String, Object> response = new HashMap<>();
//        try {
//            if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
//                response.put("success", false);
//                response.put("message", "No autorizado");
//                return response;
//            }
//
//            boolean insertado = notaVentaDAO.insertar(facturar);
//            response.put("success", insertado);
//            response.put("message", insertado ? "Registro agregado correctamente" : "Error al agregar registro");
//
//        } catch (Exception e) {
//            response.put("success", false);
//            response.put("message", "Error: " + e.getMessage());
//            e.printStackTrace();
//        }
//        return response;
//    }
    /**
     * Actualizar registro de Facturar
     */
    @PostMapping("/contaduria/facturar/actualizar")
    @ResponseBody
    public Map<String, Object> actualizarFacturar(@RequestBody NotaVenta facturar, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
                response.put("success", false);
                response.put("message", "No autorizado");
                return response;
            }

            int plantaSesion = obtenerPlantaSesion(session);
            NotaVenta actual = notaVentaDAO.obtenerPorId(facturar.getId());
            if (actual == null || (plantaSesion > 0 && actual.getPlantaId() != plantaSesion)) {
                response.put("success", false);
                response.put("message", "La nota no pertenece a tu planta");
                return response;
            }
            facturar.setPlantaId(actual.getPlantaId());
            boolean actualizado = notaVentaDAO.actualizar(facturar);
            response.put("success", actualizado);
            response.put("message", actualizado ? "Registro actualizado correctamente" : "Error al actualizar registro");

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            e.printStackTrace();
        }
        return response;
    }

    /**
     * Eliminar registro de Facturar
     */
    @PostMapping("/contaduria/facturar/eliminar")
    @ResponseBody
    public Map<String, Object> eliminarFacturar(@RequestBody Map<String, Object> request, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
                response.put("success", false);
                response.put("message", "No autorizado");
                return response;
            }

            int id = Integer.parseInt(request.get("id").toString());
            int plantaSesion = obtenerPlantaSesion(session);
            NotaVenta actual = notaVentaDAO.obtenerPorId(id);
            if (actual == null || (plantaSesion > 0 && actual.getPlantaId() != plantaSesion)) {
                response.put("success", false);
                response.put("message", "La nota no pertenece a tu planta");
                return response;
            }
            boolean eliminado = notaVentaDAO.eliminar(id);

            response.put("success", eliminado);
            response.put("message", eliminado ? "Registro eliminado correctamente" : "Error al eliminar registro");

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            e.printStackTrace();
        }
        return response;
    }

    /**
     * Muestra la vista de personal
     */
    @GetMapping("/contaduria/personal")
    public String mostrarPersonal(Model model, HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            return "redirect:/";
        }

        return "redirect:/app?m=contaduria_personal";

    }

    // ==================== MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œDULO PERSONAL (CORREGIDO) ====================
    @PostMapping("/contaduria/personal/agregar")
    @ResponseBody
    public Map<String, Object> agregarPersonal(@RequestBody Map<String, Object> requestData, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
                response.put("success", false);
                response.put("message", "No autorizado");
                return response;
            }

            Personal personal = mapearDatosPersonal(requestData);
            int plantaSesion = obtenerPlantaSesion(session);
            if (plantaSesion > 0) {
                personal.setPlanta(String.valueOf(plantaSesion));
            }
            boolean insertado = new PersonalDAO().insertar(personal);

            response.put("success", insertado);
            response.put("message", insertado ? "Registro agregado correctamente" : "Error al insertar en la base de datos");
        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Fallo tÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©cnico: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/contaduria/personal/actualizar")
    @ResponseBody
    public Map<String, Object> actualizarPersonal(@RequestBody Map<String, Object> requestData, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
                response.put("success", false);
                response.put("message", "No autorizado");
                return response;
            }

            Personal personal = mapearDatosPersonal(requestData);
            int plantaSesion = obtenerPlantaSesion(session);
            PersonalDAO dao = new PersonalDAO();
            if (plantaSesion > 0) {
                Personal actual = dao.obtenerPorIdEnPlanta(personal.getId(), Integer.valueOf(plantaSesion));
                if (actual == null) {
                    response.put("success", false);
                    response.put("message", "El empleado no pertenece a tu planta");
                    return response;
                }
                personal.setPlanta(String.valueOf(plantaSesion));
            }
            boolean actualizado = dao.actualizarEnPlanta(personal, plantaSesion > 0 ? Integer.valueOf(plantaSesion) : null);

            response.put("success", actualizado);
            response.put("message", actualizado ? "Registro actualizado correctamente" : "No se encontrÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³ el ID para actualizar");
        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Fallo tÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©cnico: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/contaduria/personal/eliminar")
    @ResponseBody
    public Map<String, Object> eliminarPersonal(@RequestBody Map<String, Object> request, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
                response.put("success", false);
                response.put("message", "No autorizado");
                return response;
            }

            // Usamos el nuevo nombre de la funciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n que pusimos
            int id = convertirDatoEntero(request.get("id"));
            System.out.println("Controller -> ID a eliminar: " + id);

            int plantaSesion = obtenerPlantaSesion(session);
            PersonalDAO dao = new PersonalDAO();
            if (plantaSesion > 0 && dao.obtenerPorIdEnPlanta(id, Integer.valueOf(plantaSesion)) == null) {
                response.put("success", false);
                response.put("message", "El empleado no pertenece a tu planta");
                return response;
            }

            boolean eliminado = dao.eliminarEnPlanta(id, plantaSesion > 0 ? Integer.valueOf(plantaSesion) : null);

            response.put("success", eliminado);
            response.put("message", eliminado ? "Registro eliminado correctamente" : "No se encontrÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³ el registro para eliminar");

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
        }
        return response;
    }

    // NUEVO NOMBRE DE FUNCIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN PARA EVITAR CONFLICTOS
    private int convertirDatoEntero(Object valor) {
        if (valor == null || valor.toString().trim().isEmpty()) {
            return 0;
        }
        try {
            // Elimina decimales si vienen del JSON (ej: 127.0 -> 127)
            String limpia = valor.toString().split("\\.")[0];
            return Integer.parseInt(limpia.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    // Mapeo manual para asegurar que ningÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Âºn campo sea nulo al ir al DAO
    private BigDecimal parseBigDecimalSeguro(Object valor, String def) {
        if (valor == null || String.valueOf(valor).trim().isEmpty()) {
            return new BigDecimal(def);
        }
        try {
            return new BigDecimal(String.valueOf(valor).trim());
        } catch (Exception ex) {
            return new BigDecimal(def);
        }
    }

    private BigDecimal parseBigDecimalNullable(Object valor) {
        if (valor == null) {
            return null;
        }
        String txt = String.valueOf(valor).trim();
        if (txt.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(txt);
        } catch (Exception ex) {
            return null;
        }
    }

    private boolean parseBooleanFlexible(Object valor) {
        if (valor == null) {
            return false;
        }
        String txt = String.valueOf(valor).trim();
        if (txt.isEmpty()) {
            return false;
        }
        return "1".equals(txt)
                || "true".equalsIgnoreCase(txt)
                || "si".equalsIgnoreCase(txt)
                || "sí".equalsIgnoreCase(txt)
                || "yes".equalsIgnoreCase(txt);
    }

    private BigDecimal aplicarAjusteEspecialSinIva(BigDecimal totalSinIvaBase,
                                                   boolean precioEspecial,
                                                   String ajusteEspecialModo,
                                                   BigDecimal ajusteEspecialSinIva) {
        BigDecimal totalBase = totalSinIvaBase == null ? BigDecimal.ZERO : totalSinIvaBase;
        if (!precioEspecial) {
            return totalBase.max(BigDecimal.ZERO).setScale(6, RoundingMode.HALF_UP);
        }

        BigDecimal monto = ajusteEspecialSinIva == null ? BigDecimal.ZERO : ajusteEspecialSinIva;
        if (monto.compareTo(BigDecimal.ZERO) < 0) {
            monto = BigDecimal.ZERO;
        }

        BigDecimal totalAjustado;
        if ("restar".equalsIgnoreCase(String.valueOf(ajusteEspecialModo).trim())) {
            totalAjustado = totalBase.subtract(monto);
            if (totalAjustado.compareTo(BigDecimal.ZERO) < 0) {
                totalAjustado = BigDecimal.ZERO;
            }
        } else {
            totalAjustado = totalBase.add(monto);
        }
        return totalAjustado.setScale(6, RoundingMode.HALF_UP);
    }

    private String serializarComoJsonSeguro(Object valor) {
        if (valor == null) {
            return "";
        }
        try {
            if (valor instanceof String) {
                String txt = String.valueOf(valor).trim();
                return txt.isEmpty() ? "" : txt;
            }
            return new Gson().toJson(valor);
        } catch (Exception ex) {
            return "";
        }
    }

    private java.sql.Date parseSqlDateSeguro(Object valor) {
        if (valor == null) {
            return null;
        }
        String txt = String.valueOf(valor).trim();
        if (txt.isEmpty()) {
            return null;
        }
        try {
            return java.sql.Date.valueOf(txt);
        } catch (Exception ex) {
            return null;
        }
    }

    private List<PrecioFormulaConfigDAO.EvidenciaPdf> parseEvidenciasPdf(Object valor) {
        List<PrecioFormulaConfigDAO.EvidenciaPdf> out = new ArrayList<>();
        if (!(valor instanceof List<?>)) {
            return out;
        }
        List<?> rows = (List<?>) valor;
        if (rows.size() > 120) {
            throw new IllegalArgumentException("Se recibieron demasiados PDFs de evidencia en una sola captura.");
        }
        for (Object rowObj : rows) {
            if (!(rowObj instanceof Map<?, ?>)) {
                continue;
            }
            Map<?, ?> row = (Map<?, ?>) rowObj;
            String base64 = textoSeguro(row.get("base64"), "");
            if (base64.isEmpty()) {
                continue;
            }

            byte[] bytes;
            try {
                bytes = Base64.getDecoder().decode(base64);
            } catch (Exception ex) {
                throw new IllegalArgumentException("Un PDF de evidencia no tiene Base64 valido.");
            }
            if (bytes == null || bytes.length <= 0) {
                continue;
            }
            if (bytes.length > (10 * 1024 * 1024)) {
                throw new IllegalArgumentException("Hay un PDF de evidencia mayor a 10MB.");
            }

            String seccion = textoSeguro(row.get("seccion"), "OPERACION").toUpperCase(Locale.ROOT);
            if (!"OPERACION".equals(seccion) && !"FLETE".equals(seccion)) {
                seccion = "OPERACION";
            }
            String clave = textoSeguro(row.get("conceptoClave"), "");
            String concepto = textoSeguro(row.get("conceptoNombre"), "");
            if (clave.isEmpty() || concepto.isEmpty()) {
                continue;
            }
            String fuente = textoSeguro(row.get("fuenteReciboNomina"), textoSeguro(row.get("fuente"), ""));
            String nombreArchivo = textoSeguro(row.get("nombreArchivo"), "soporte.pdf");
            if (!nombreArchivo.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
                nombreArchivo = nombreArchivo + ".pdf";
            }
            String mimeType = textoSeguro(row.get("mimeType"), "application/pdf").toLowerCase(Locale.ROOT);
            if (!mimeType.contains("pdf")) {
                mimeType = "application/pdf";
            }
            Integer tamano = convertirDatoEnteroSeguro(row.get("sizeBytes"));
            if (tamano == null || tamano.intValue() <= 0) {
                tamano = Integer.valueOf(bytes.length);
            }

            out.add(new PrecioFormulaConfigDAO.EvidenciaPdf(
                    seccion,
                    clave,
                    concepto,
                    fuente,
                    nombreArchivo,
                    mimeType,
                    bytes,
                    tamano
            ));
        }
        return out;
    }

    private String textoSeguro(Object valor, String def) {
        if (valor == null) {
            return def;
        }
        String txt = String.valueOf(valor).trim();
        return txt.isEmpty() ? def : txt;
    }

    private Personal mapearDatosPersonal(Map<String, Object> data) {
        Personal p = new Personal();
        p.setId(convertirDatoEntero(data.get("id")));
        p.setNombreCompleto(String.valueOf(data.getOrDefault("nombreCompleto", "")));
        p.setEdad(convertirDatoEntero(data.get("edad")));
        p.setPuesto(String.valueOf(data.getOrDefault("puesto", "")));
        p.setTelefono(String.valueOf(data.getOrDefault("telefono", "")));
        p.setSeguroSocial(String.valueOf(data.getOrDefault("seguroSocial", "")));
        p.setPlanta(String.valueOf(data.getOrDefault("planta", ""))); // Texto libre
        p.setEstado(String.valueOf(data.getOrDefault("estado", "ACTIVO")));
        p.setRfc(String.valueOf(data.getOrDefault("rfc", "")));
        p.setCurp(String.valueOf(data.getOrDefault("curp", "")));
        return p;
    }

    /**
     * MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©todo auxiliar para convertir Map a objeto Personal
     */
    private Personal convertirMapAPersonal(Map<String, Object> datos) {
        Personal personal = new Personal();

        // Debug: mostrar todos los datos recibidos
        System.out.println("=== CONVERSIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN MAP A PERSONAL ===");

        // Manejar todos los campos numÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©ricos de forma segura
        if (datos.containsKey("id")) {
            Object idValue = datos.get("id");
            System.out.println("ID value: " + idValue + " (Tipo: " + (idValue != null ? idValue.getClass().getSimpleName() : "null") + ")");
            personal.setId(convertirAEntero(idValue));
        }

        if (datos.containsKey("edad")) {
            Object edadValue = datos.get("edad");
            System.out.println("Edad value: " + edadValue + " (Tipo: " + (edadValue != null ? edadValue.getClass().getSimpleName() : "null") + ")");
            personal.setEdad(convertirAEntero(edadValue));
        }

        // Campos string
        personal.setNombreCompleto(obtenerString(datos, "nombreCompleto"));
        personal.setPuesto(obtenerString(datos, "puesto"));
        personal.setTelefono(obtenerString(datos, "telefono"));
        personal.setSeguroSocial(obtenerString(datos, "seguroSocial"));
        personal.setPlanta(obtenerString(datos, "planta"));
        personal.setEstado(obtenerString(datos, "estado"));
        personal.setRfc(obtenerString(datos, "rfc"));
        personal.setCurp(obtenerString(datos, "curp"));

        return personal;
    }

    /**
     * MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©todo auxiliar para obtener valores string
     */
    private String obtenerString(Map<String, Object> datos, String clave) {
        if (datos.containsKey(clave)) {
            Object value = datos.get(clave);
            if (value != null) {
                // Si es booleano "false", convertirlo a string vacÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â­o
                if (value instanceof Boolean) {
                    return ((Boolean) value) ? "true" : "";
                }
                return value.toString();
            }
        }
        return "";
    }

    /**
     * MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©todo auxiliar para convertir seguridad a entero
     */
    private int convertirAEnteros(Object valor) {
        if (valor == null) {
            System.out.println("Valor nulo recibido para conversiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n a entero");
            return 0;
        }

        if (valor instanceof Number) {
            return ((Number) valor).intValue();
        }

        if (valor instanceof String) {
            String strVal = (String) valor;
            try {
                // Primero intenta como double y luego convierte a int
                double doubleVal = Double.parseDouble(strVal);
                return (int) doubleVal;
            } catch (NumberFormatException e) {
                System.out.println("Error al convertir string a nÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Âºmero: '" + strVal + "'");
                return 0;
            }
        }

        if (valor instanceof Boolean) {
            // Si recibe un booleano, devolver 0 o 1
            return ((Boolean) valor) ? 1 : 0;
        }

        System.out.println("Tipo de valor no soportado para conversiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n: " + valor.getClass().getSimpleName());
        return 0;
    }

    /**
     * MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©todo auxiliar para convertir seguridad a entero
     */
    private int convertirAEntero(Object valor) {
        if (valor == null) {
            throw new IllegalArgumentException("El valor no puede ser nulo");
        }

        if (valor instanceof Number) {
            return ((Number) valor).intValue();
        }

        if (valor instanceof String) {
            String strVal = (String) valor;
            try {
                // Primero intenta como double y luego convierte a int
                double doubleVal = Double.parseDouble(strVal);
                return (int) doubleVal;
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("El valor '" + strVal + "' no es un nÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Âºmero vÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡lido");
            }
        }

        throw new IllegalArgumentException("Tipo de valor no soportado: " + valor.getClass().getName());
    }

    /**
     * MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©todo auxiliar para convertir Map a objeto Personal
     */
    private Personal convertirMapAPersonales(Map<String, Object> datos) {
        Personal personal = new Personal();

        // Manejar todos los campos numÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©ricos de forma segura
        if (datos.containsKey("id")) {
            personal.setId(convertirAEntero(datos.get("id")));
        }

        if (datos.containsKey("edad")) {
            personal.setEdad(convertirAEntero(datos.get("edad")));
        }

        // Campos string
        if (datos.containsKey("nombreCompleto")) {
            personal.setNombreCompleto(datos.get("nombreCompleto").toString());
        }

        if (datos.containsKey("puesto")) {
            personal.setPuesto(datos.get("puesto").toString());
        }

        if (datos.containsKey("telefono")) {
            personal.setTelefono(datos.get("telefono").toString());
        }

        if (datos.containsKey("seguroSocial")) {
            personal.setSeguroSocial(datos.get("seguroSocial").toString());
        }

        if (datos.containsKey("planta")) {
            personal.setPlanta(datos.get("planta").toString());
        }

        if (datos.containsKey("estado")) {
            personal.setEstado(datos.get("estado").toString());
        }

        if (datos.containsKey("rfc")) {
            personal.setRfc(datos.get("rfc").toString());
        }

        if (datos.containsKey("curp")) {
            personal.setCurp(datos.get("curp").toString());
        }

        return personal;
    }

    /**
     * Muestra la vista de Concreteras
     */
    @GetMapping("/contaduria/concreteras")
    public String mostrarConcreteras(Model model, HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            return "redirect:/";
        }

        return "redirect:/app?m=contaduria_concreteras";
    }

    @PostMapping("/contaduria/concreteras/agregar")
    @ResponseBody
    public Map<String, Object> agregarConcretera(@RequestBody Concreteras concretera, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
                response.put("success", false);
                response.put("message", "No autorizado");
                return response;
            }
            response.put("success", false);
            response.put("message", "La concretera se administra solo sobre la planta asignada");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/contaduria/concreteras/actualizar")
    @ResponseBody
    public Map<String, Object> actualizarConcretera(@RequestBody Map<String, Object> request, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
                response.put("success", false);
                response.put("message", "No autorizado");
                return response;
            }

            // --- PROCESAMIENTO SEGURO DE NÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡MEROS ---
            // Usamos una funciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n que elimina el ".0" antes de convertir a int
            int id = limpiarEntero(request.get("id"));
            int trabajadores = limpiarEntero(request.get("numTrabajadores"));
            int camiones = limpiarEntero(request.get("numCamiones"));
            int plantaSesion = obtenerPlantaSesion(session);
            if (plantaSesion > 0 && id != plantaSesion) {
                response.put("success", false);
                response.put("message", "La concretera no pertenece a tu planta");
                return response;
            }

            // Para decimales usamos Double.parseDouble
            double produccion = 0;
            if (request.get("produccionDiaria") != null) {
                produccion = Double.parseDouble(request.get("produccionDiaria").toString());
            }

            Concreteras c = new Concreteras();
            c.setId(id);
            c.setNombre((String) request.get("nombre"));
            c.setRfc((String) request.get("rfc"));
            c.setDireccion((String) request.get("direccion"));
            c.setTelefono((String) request.get("telefono"));
            c.setCorreo((String) request.get("correo"));
            c.setProduccionDiaria(produccion);
            c.setNumTrabajadores(trabajadores);
            c.setNumCamiones(camiones);
            c.setResponsable((String) request.get("responsable"));
            c.setTelefonoResponsable((String) request.get("telefonoResponsable"));
            if (plantaSesion > 0) {
                c.setId(plantaSesion);
            }

            boolean exito = concreterasDAO.actualizarConcretera(c);
            response.put("success", exito);
            response.put("message", exito ? "Planta actualizada correctamente" : "No se realizaron cambios en la base de datos");

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            // AquÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â­ verÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡s el error detallado si algo mÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡s falla
            response.put("message", "Error tÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©cnico: " + e.getMessage());
        }
        return response;
    }

    /**
     * MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©todo auxiliar para limpiar nÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Âºmeros que vienen como "21.0" desde JSON
     */
    private int limpiarEntero(Object valor) {
        if (valor == null || valor.toString().trim().isEmpty()) {
            return 0;
        }
        try {
            // Convertimos a string, quitamos lo que estÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â© despuÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©s del punto y parseamos
            String limpia = valor.toString().split("\\.")[0];
            return Integer.parseInt(limpia);
        } catch (Exception e) {
            return 0;
        }
    }

    @PostMapping("/contaduria/concreteras/eliminar")
    @ResponseBody
    public Map<String, Object> eliminarConcretera(@RequestBody Map<String, Object> request, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
                response.put("success", false);
                response.put("message", "No autorizado");
                return response;
            }

            // DEPURACIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN: Ver quÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â© tipo de objeto es
            Object idRaw = request.get("id");
            int id;

            if (idRaw instanceof Number) {
                // Si es Double (1.0) o Integer (1), esto lo convierte a entero puro (1)
                id = ((Number) idRaw).intValue();
            } else {
                // Si llega como String, quitamos decimales si los hay y convertimos
                String idStr = idRaw.toString().split("\\.")[0];
                id = Integer.parseInt(idStr);
            }

            System.out.println("DEBUG ELIMINAR - ID final procesado: " + id);

            int plantaSesion = obtenerPlantaSesion(session);
            if (plantaSesion > 0 && id != plantaSesion) {
                response.put("success", false);
                response.put("message", "La concretera no pertenece a tu planta");
                return response;
            }
            boolean exito = false;
            if (!exito) {
                response.put("success", false);
                response.put("message", "La concretera asignada no se puede eliminar desde este perfil");
                return response;
            }
            response.put("success", exito);
            response.put("message", exito ? "Eliminado correctamente" : "No se encontrÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³ el ID en la BD");

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error procesando ID: " + e.getMessage());
        }
        return response;
    }

    /**
     * Obtener lista de mantenimientos para el contador
     */
    @GetMapping("/contaduria/mantenimientos")
    public String verMantenimientos(Model model, HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            return "redirect:/login";
        }

        try {
            MantenimientosDAO dao = new MantenimientosDAO();
            List<Mantenimiento> lista = dao.obtenerTodos(); // ahora sÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â­ funciona

            model.addAttribute("listaMantenimientos", lista);
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("listaMantenimientos", new ArrayList<>());
        }

        return "redirect:/app?m=contaduria_mantenimientos";
    }

    @PostMapping("/contaduria/mantenimientos/aceptar")
    @ResponseBody
    public Map<String, Object> aceptarMantenimiento(@RequestBody Map<String, Object> request, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
                response.put("success", false);
                response.put("message", "No autorizado");
                return response;
            }

            // CORRECCIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN: Parsear el ID correctamente
            Object idObj = request.get("id");
            int id;

            if (idObj instanceof Double) {
                id = ((Double) idObj).intValue();
            } else if (idObj instanceof Integer) {
                id = (Integer) idObj;
            } else {
                // Parsear desde String
                String idStr = idObj.toString();
                if (idStr.contains(".")) {
                    id = (int) Double.parseDouble(idStr);
                } else {
                    id = Integer.parseInt(idStr);
                }
            }

            double presupuesto = Double.parseDouble(request.get("presupuesto").toString());

            // Crear instancia de DAO
            MantenimientosDAO dao = new MantenimientosDAO();
            boolean exito = dao.aprobarSolicitud(id, presupuesto);

            response.put("success", exito);
            response.put("message", exito ? "Mantenimiento aprobado correctamente" : "No se pudo aprobar");

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            e.printStackTrace();
        }
        return response;
    }

    @PostMapping("/contaduria/mantenimientos/rechazar")
    @ResponseBody
    public Map<String, Object> rechazarMantenimiento(@RequestBody Map<String, Object> request, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
                response.put("success", false);
                response.put("message", "No autorizado");
                return response;
            }

            // CORRECCIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN: Parsear el ID correctamente aquÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â­ tambiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©n
            Object idObj = request.get("id");
            int id;

            if (idObj instanceof Double) {
                id = ((Double) idObj).intValue();
            } else if (idObj instanceof Integer) {
                id = (Integer) idObj;
            } else {
                String idStr = idObj.toString();
                if (idStr.contains(".")) {
                    id = (int) Double.parseDouble(idStr);
                } else {
                    id = Integer.parseInt(idStr);
                }
            }

            // Crear instancia de DAO
            MantenimientosDAO dao = new MantenimientosDAO();
            boolean exito = dao.rechazarSolicitud(id);

            response.put("success", exito);
            response.put("message", exito ? "Mantenimiento rechazado correctamente" : "No se pudo rechazar");

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            e.printStackTrace();
        }
        return response;
    }

    /**
     * Obtener lista de consumo de inventario para contadurÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â­a
     */
    @GetMapping("/contaduria/consumo_inv")
    public String verConsumoInventario(Model model, HttpSession session) {
        System.out.println("=== ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â°ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¸ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¦ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ INICIANDO CONTROLADOR ===");

        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            return "redirect:/login";
        }

        try {
            ConsumoInventarioDAO consumoDAO = new ConsumoInventarioDAO();
            MaterialDAO materialDAO = new MaterialDAO();

            // 1. Obtener materiales
            System.out.println("ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â°ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¸ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¦ Obteniendo materiales...");
            List<Material> listaMateriales = materialDAO.obtenerTodos();
            System.out.println("ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¦ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã¢â‚¬Å“ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¦ Materiales obtenidos: " + listaMateriales.size());

            // 2. Debug detallado de materiales
            for (Material material : listaMateriales) {
                System.out.println("   Material: " + material.getId() + " - "
                        + material.getNombre() + " | "
                        + material.getTipo() + " | "
                        + material.getUnidadMedida());
            }

            // 3. Obtener consumos
            System.out.println("ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â°ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¸ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â  Obteniendo consumos...");
            Map<Integer, Double> consumoPorMaterial = new HashMap<>();
            int plantaId = obtenerPlantaSesion(session);
            for (Material material : listaMateriales) {
                double consumo = plantaId > 0
                        ? consumoDAO.obtenerConsumoTotalPorMaterialYPlanta(material.getId(), 30, plantaId)
                        : consumoDAO.obtenerConsumoTotalPorMaterial(material.getId(), 30);
                consumoPorMaterial.put(material.getId(), consumo);
                System.out.println("   Consumo " + material.getNombre() + ": " + consumo);
            }

            // 4. Pasar datos al modelo
            model.addAttribute("listaMateriales", listaMateriales);
            model.addAttribute("consumoPorMaterial", consumoPorMaterial);

            System.out.println("ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¦ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã¢â‚¬Å“ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¦ Datos cargados en modelo:");
            System.out.println("   - listaMateriales: " + listaMateriales.size() + " elementos");
            System.out.println("   - consumoPorMaterial: " + consumoPorMaterial.size() + " elementos");

        } catch (Exception e) {
            System.out.println("ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚ÂÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¾ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ ERROR: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", e.getMessage());
        }

        System.out.println("=== ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â°ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¸ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚ÂÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â FIN CONTROLADOR ===");
        return "redirect:/app?m=contaduria_consumo";
    }

    // ==================== MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œDULO DE ADMINISTRACIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN ====================
    /**
     * CONTROLADORES DE ADMINISTRACIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN Funciones: - GestiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n completa de usuarios
     * y roles - AdministraciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n de pedidos y clientes - Mantenimiento de
     * concreteras - GeneraciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n de reportes administrativos - GestiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n de
     * mantenimientos - Control total de inventarios - AdministraciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n de notas
     * de venta
     */
    /**
     * Dashboard principal del administrador Muestra mÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©tricas generales del
     * sistema
     */

    @GetMapping("/api/contaduria/dashboard")
    @ResponseBody
    public ResponseEntity<?> apiContaduriaDashboard(HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        Map<String, Object> out = new HashMap<>();
        try {
            int planta = obtenerPlantaSesion(session);
            List<Inventario> inv = planta > 0 ? inventarioDAO.listarPorPlanta(planta) : inventarioDAO.listar();
            List<NotaVenta> notas = filtrarNotasPorPlanta(notaVentaDAO.listar(), planta);
            out.put("success", true);
            out.put("inventarios", inv != null ? inv.size() : 0);
            out.put("notas", notas != null ? notas.size() : 0);
            out.put("pendientesPago", filtrarNotasPorPlanta(notaVentaDAO.obtenerNotasConSaldoPendiente(), planta).size());
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/contaduria/inventarios")
    @ResponseBody
    public ResponseEntity<?> apiContaduriaInventarios(HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int planta = obtenerPlantaSesion(session);
            List<Inventario> lista = planta > 0 ? inventarioDAO.listarPorPlanta(planta) : inventarioDAO.listar();
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("inventarios", lista);
            out.put("plantaSesion", planta);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/contaduria/notas")
    @ResponseBody
    public ResponseEntity<?> apiContaduriaNotas(HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int planta = obtenerPlantaSesion(session);
            List<NotaVenta> lista = filtrarNotasPorPlanta(notaVentaDAO.listar(), planta);
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("notas", lista);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/contaduria/facturar")
    @ResponseBody
    public ResponseEntity<?> apiContaduriaFacturar(HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int planta = obtenerPlantaSesion(session);
            List<NotaVenta> lista = filtrarNotasPorPlanta(notaVentaDAO.listar(), planta);
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("facturas", lista);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/contaduria/personal")
    @ResponseBody
    public ResponseEntity<?> apiContaduriaPersonal(HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            PersonalDAO dao = new PersonalDAO();
            int planta = obtenerPlantaSesion(session);
            List<Personal> lista = planta > 0 ? dao.obtenerPorPlanta(planta) : dao.listar();
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("personal", lista);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/contaduria/concreteras")
    @ResponseBody
    public ResponseEntity<?> apiContaduriaConcreteras(HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        Map<String, Object> out = new HashMap<>();
        out.put("success", true);
        out.put("concreteras", new ArrayList<>());
        try {
            int planta = obtenerPlantaSesion(session);
            MiConcreteraDAO dao = new MiConcreteraDAO();
            List<Map<String, Object>> resumen = construirResumenConcreteras(planta > 0 ? planta : null);
            out.put("success", true);
            out.put("concreteras", resumen);
            if (planta > 0) {
                Object concretera = null;
                try {
                    concretera = dao.getConcretera(planta);
                } catch (Exception ignore) {
                }
                if (concretera == null) {
                    concretera = resumen.isEmpty() ? new LinkedHashMap<String, Object>() : resumen.get(0);
                }
                out.put("concretera", concretera);
                out.put("produccionTotal", dao.getProduccionTotal(planta));
                out.put("ventasRecientes", dao.getVentasRecientes(planta));
                out.put("pedidosPendientes", dao.getPedidosPendientes(planta));
                out.put("inventarioCritico", dao.getInventarioCritico(planta, 10));
                out.put("unidades", dao.getUnidades(planta));
            }
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            out.put("warning", ex.getMessage());
            return ResponseEntity.ok(out);
        }
    }

    @GetMapping("/api/contaduria/mantenimientos")
    @ResponseBody
    public ResponseEntity<?> apiContaduriaMantenimientos(HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        Map<String, Object> out = new HashMap<>();
        out.put("success", true);
        out.put("mantenimientos", new ArrayList<>());
        try {
            int planta = obtenerPlantaSesion(session);
            List<Map<String, Object>> lista = new ArrayList<>();
            List<Map<String, Object>> bitacora = mantenimientoOperativoDAO.listarBitacora(planta > 0 ? planta : null, null);
            for (Map<String, Object> m : bitacora) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", m.get("id"));
                row.put("unidad", m.get("unidad"));
                row.put("equipo", m.get("unidad"));
                row.put("tipoCamion", m.get("unidad"));
                row.put("descripcion", m.get("descripcion"));
                row.put("detalle", m.get("descripcion"));
                row.put("estado", m.get("estado"));
                row.put("presupuesto", m.get("costo"));
                row.put("fecha", m.get("fecha"));
                lista.add(row);
            }
            out.put("success", true);
            out.put("mantenimientos", lista);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            out.put("warning", ex.getMessage());
            return ResponseEntity.ok(out);
        }
    }

    @GetMapping("/api/contaduria/consumo")
    @ResponseBody
    public ResponseEntity<?> apiContaduriaConsumo(HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            ConsumoInventarioDAO consumoDAO = new ConsumoInventarioDAO();
            List<Material> listaMateriales = materialDAO.obtenerTodos();
            Map<Integer, Double> consumoPorMaterial = new HashMap<>();
            int plantaId = obtenerPlantaSesion(session);
            for (Material material : listaMateriales) {
                double consumo = plantaId > 0
                        ? consumoDAO.obtenerConsumoTotalPorMaterialYPlanta(material.getId(), 30, plantaId)
                        : consumoDAO.obtenerConsumoTotalPorMaterial(material.getId(), 30);
                consumoPorMaterial.put(material.getId(), consumo);
            }
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("listaMateriales", listaMateriales);
            out.put("consumoPorMaterial", consumoPorMaterial);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/contaduria/agregados")
    @ResponseBody
    public ResponseEntity<?> apiContaduriaAgregados(HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int planta = obtenerPlantaSesion(session);
            AgregadoDAO dao = new AgregadoDAO();
            List<Agregado> lista = planta > 0 ? dao.obtenerPorPlanta(planta) : dao.obtenerTodos();
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("agregados", lista);
            out.put("plantaSesion", planta);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/contaduria/remisiones")
    @ResponseBody
    public ResponseEntity<?> apiContaduriaRemisiones(HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int planta = obtenerPlantaSesion(session);
            List<Remision> lista = filtrarRemisionesPorPlanta(remisionDAO.obtenerTodos(), planta);
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("remisiones", lista);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/contaduria/expedientes")
    @ResponseBody
    public ResponseEntity<?> apiContaduriaExpedientes(HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int planta = obtenerPlantaSesion(session);
            if (planta <= 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "Usuario sin planta asignada"));
            }
            PersonalDAO personalDAO = new PersonalDAO();
            List<Personal> lista = personalDAO.obtenerPorPlanta(planta);
            List<Map<String, Object>> empleados = new ArrayList<>();
            for (Personal p : lista) {
                Map<String, Object> row = new HashMap<>();
                row.put("id", p.getId());
                row.put("nombreCompleto", p.getNombreCompleto());
                row.put("puesto", p.getPuesto());
                row.put("telefono", p.getTelefono());
                row.put("rfc", p.getRfc());
                row.put("curp", p.getCurp());
                row.put("planta", p.getPlanta());
                row.put("estado", p.getEstado());
                row.put("documentos", personalExpedienteDAO.contarDocumentosPorPersonal(p.getId(), planta > 0 ? planta : null));
                empleados.add(row);
            }
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("plantaSesion", planta);
            out.put("empleados", empleados);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/contaduria/expedientes/{personalId}/documentos")
    @ResponseBody
    public ResponseEntity<?> apiContaduriaExpedienteDocumentos(@PathVariable("personalId") int personalId, HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int planta = obtenerPlantaSesion(session);
            if (planta <= 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "Usuario sin planta asignada"));
            }
            Integer plantaFiltro = planta;
            if (!personalExpedienteDAO.personalPertenecePlanta(personalId, plantaFiltro)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Collections.singletonMap("message", "Empleado fuera de tu planta"));
            }
            List<Map<String, Object>> docs = personalExpedienteDAO.listarDocumentos(personalId, plantaFiltro);
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("documentos", docs);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @PostMapping("/api/contaduria/expedientes/{personalId}/documentos")
    @ResponseBody
    public ResponseEntity<?> apiContaduriaExpedienteSubirDocumento(@PathVariable("personalId") int personalId,
                                                                    @RequestBody Map<String, Object> payload,
                                                                    HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int planta = obtenerPlantaSesion(session);
            if (planta <= 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "Usuario sin planta asignada"));
            }
            Integer plantaFiltro = planta;
            if (!personalExpedienteDAO.personalPertenecePlanta(personalId, plantaFiltro)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Collections.singletonMap("message", "Empleado fuera de tu planta"));
            }

            String nombreArchivo = payload.get("nombreArchivo") != null ? String.valueOf(payload.get("nombreArchivo")).trim() : "";
            String tipoDocumento = payload.get("tipoDocumento") != null ? String.valueOf(payload.get("tipoDocumento")).trim() : "GENERAL";
            String mimeType = payload.get("mimeType") != null ? String.valueOf(payload.get("mimeType")).trim() : "application/octet-stream";
            String base64 = payload.get("base64") != null ? String.valueOf(payload.get("base64")).trim() : "";

            if (nombreArchivo.isEmpty() || base64.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "Archivo requerido"));
            }

            byte[] bytes;
            try {
                bytes = Base64.getDecoder().decode(base64);
            } catch (Exception ex) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "Contenido base64 invalido"));
            }
            if (bytes.length <= 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "Archivo vacio"));
            }
            if (bytes.length > (15 * 1024 * 1024)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "Archivo excede 15MB"));
            }

            Usuario usuario = (Usuario) session.getAttribute("usuario");
            Integer usuarioId = (usuario != null) ? usuario.getId() : null;

            int id = personalExpedienteDAO.insertarDocumento(personalId, plantaFiltro, nombreArchivo, tipoDocumento, mimeType, bytes, usuarioId);
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("id", id);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/contaduria/expedientes/documentos/{docId}/descargar")
    public void apiContaduriaExpedienteDescargarDocumento(@PathVariable("docId") int docId,
                                                           HttpSession session,
                                                           HttpServletResponse response) throws IOException {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        try {
            int planta = obtenerPlantaSesion(session);
            if (planta <= 0) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            Map<String, Object> doc = personalExpedienteDAO.obtenerDocumentoParaDescarga(docId, planta);
            if (doc == null || doc.get("archivo") == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            String mime = doc.get("mimeType") != null ? String.valueOf(doc.get("mimeType")) : "application/octet-stream";
            String fileName = doc.get("nombreArchivo") != null ? String.valueOf(doc.get("nombreArchivo")) : ("documento_" + docId);
            byte[] bytes = (byte[]) doc.get("archivo");

            response.setContentType(mime);
            response.setContentLength(bytes.length);
            String safeName = URLEncoder.encode(fileName, "UTF-8").replace("+", "%20");
            response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + safeName);
            response.getOutputStream().write(bytes);
            response.flushBuffer();
        } catch (Exception ex) {
            ex.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/api/contaduria/expedientes/documentos/{docId}")
    @ResponseBody
    public ResponseEntity<?> apiContaduriaExpedienteEliminarDocumento(@PathVariable("docId") int docId,
                                                                       HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int planta = obtenerPlantaSesion(session);
            if (planta <= 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "Usuario sin planta asignada"));
            }
            int eliminados = personalExpedienteDAO.eliminarDocumento(docId, planta);
            if (eliminados <= 0) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Collections.singletonMap("message", "Documento no encontrado"));
            }
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("deleted", eliminados);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/contaduria/control-agregados")
    @ResponseBody
    public ResponseEntity<?> apiContaduriaControlAgregados(HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int plantaId = obtenerPlantaSesion(session);
            Map<String, Object> out = construirAnaliticaControlAgregadosReal(plantaId);
            out.put("success", true);
            out.put("plantaId", plantaId);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/admin/control-agregados")
    @ResponseBody
    public ResponseEntity<?> apiAdminControlAgregados(
            @RequestParam(name = "plantaId", required = false) Integer plantaId,
            HttpSession session) {
        if (!validarSesionYRol(session, "ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int planta = plantaId != null ? Math.max(plantaId, 0) : 0;
            Map<String, Object> out = construirAnaliticaControlAgregadosReal(planta);
            out.put("success", true);
            out.put("plantaId", planta);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    private Map<String, Object> construirAnaliticaControlAgregados(int plantaId) throws SQLException {
        Map<String, BigDecimal> entradasPorMaterial = new LinkedHashMap<>();
        Map<String, BigDecimal> consumoPorMaterial = new LinkedHashMap<>();
        Map<String, BigDecimal> stockPorMaterial = new LinkedHashMap<>();
        Map<String, String> unidadPorMaterial = new LinkedHashMap<>();
        Map<LocalDate, BigDecimal> entradasDiarias = new LinkedHashMap<>();
        Map<LocalDate, BigDecimal> consumoDiario = new LinkedHashMap<>();
        Map<String, BigDecimal> entradasMensuales = new LinkedHashMap<>();
        Map<String, BigDecimal> consumoMensual = new LinkedHashMap<>();
        List<Map<String, Object>> dieselAnomalias = new ArrayList<>();

        LocalDate hoy = LocalDate.now();
        LocalDate inicioDiario = hoy.minusDays(29);
        LocalDate inicioMensual = hoy.minusMonths(11).withDayOfMonth(1);
        BigDecimal dieselEntradas = BigDecimal.ZERO;
        BigDecimal dieselConsumoJustificado = BigDecimal.ZERO;
        BigDecimal dieselConsumoNoJustificado = BigDecimal.ZERO;

        try (Connection con = conexion.getDataSource().getConnection()) {
            if (tablaExiste(con, "notas_suministro")) {
                String sqlEntradasResumen = "SELECT material_tipo, nombre_especifico, IFNULL(unidad_medida,'') AS unidad_medida, IFNULL(SUM(cantidad),0) AS total "
                        + "FROM notas_suministro WHERE (? <= 0 OR planta_id = ?) GROUP BY material_tipo, nombre_especifico, unidad_medida";
                try (PreparedStatement ps = con.prepareStatement(sqlEntradasResumen)) {
                    ps.setInt(1, plantaId);
                    ps.setInt(2, plantaId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            String key = normalizarClaveMaterial(rs.getString("material_tipo"), rs.getString("nombre_especifico"));
                            BigDecimal total = valorNuloACero(rs.getBigDecimal("total"));
                            entradasPorMaterial.put(key, valorNuloACero(entradasPorMaterial.get(key)).add(total));
                            if (!unidadPorMaterial.containsKey(key) || unidadPorMaterial.get(key).trim().isEmpty()) {
                                unidadPorMaterial.put(key, rs.getString("unidad_medida"));
                            }
                        }
                    }
                }

                String sqlEntradasDiarias = "SELECT DATE(fecha_registro) AS dia, IFNULL(SUM(cantidad),0) AS total "
                        + "FROM notas_suministro "
                        + "WHERE (? <= 0 OR planta_id = ?) AND DATE(fecha_registro) >= ? "
                        + "GROUP BY DATE(fecha_registro)";
                try (PreparedStatement ps = con.prepareStatement(sqlEntradasDiarias)) {
                    ps.setInt(1, plantaId);
                    ps.setInt(2, plantaId);
                    ps.setDate(3, java.sql.Date.valueOf(inicioDiario));
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            LocalDate dia = rs.getDate("dia").toLocalDate();
                            entradasDiarias.put(dia, valorNuloACero(rs.getBigDecimal("total")));
                        }
                    }
                }

                String sqlEntradasMensuales = "SELECT DATE_FORMAT(fecha_registro, '%Y-%m') AS ym, IFNULL(SUM(cantidad),0) AS total "
                        + "FROM notas_suministro "
                        + "WHERE (? <= 0 OR planta_id = ?) AND DATE(fecha_registro) >= ? "
                        + "GROUP BY DATE_FORMAT(fecha_registro, '%Y-%m')";
                try (PreparedStatement ps = con.prepareStatement(sqlEntradasMensuales)) {
                    ps.setInt(1, plantaId);
                    ps.setInt(2, plantaId);
                    ps.setDate(3, java.sql.Date.valueOf(inicioMensual));
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            entradasMensuales.put(rs.getString("ym"), valorNuloACero(rs.getBigDecimal("total")));
                        }
                    }
                }

                String sqlDieselEntradas = "SELECT IFNULL(SUM(cantidad),0) AS total "
                        + "FROM notas_suministro "
                        + "WHERE (? <= 0 OR planta_id = ?) "
                        + "AND (UPPER(IFNULL(material_tipo,'')) LIKE '%DIESEL%' OR UPPER(IFNULL(nombre_especifico,'')) LIKE '%DIESEL%')";
                try (PreparedStatement ps = con.prepareStatement(sqlDieselEntradas)) {
                    ps.setInt(1, plantaId);
                    ps.setInt(2, plantaId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            dieselEntradas = valorNuloACero(rs.getBigDecimal("total"));
                        }
                    }
                }
            }

            if (tablaExiste(con, "inventario_agregados")) {
                String sqlStock = "SELECT material_tipo, nombre_especifico, IFNULL(unidad_medida,'') AS unidad_medida, IFNULL(SUM(cantidad),0) AS total "
                        + "FROM inventario_agregados WHERE (? <= 0 OR planta_id = ?) GROUP BY material_tipo, nombre_especifico, unidad_medida";
                try (PreparedStatement ps = con.prepareStatement(sqlStock)) {
                    ps.setInt(1, plantaId);
                    ps.setInt(2, plantaId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            String key = normalizarClaveMaterial(rs.getString("material_tipo"), rs.getString("nombre_especifico"));
                            BigDecimal total = valorNuloACero(rs.getBigDecimal("total"));
                            stockPorMaterial.put(key, valorNuloACero(stockPorMaterial.get(key)).add(total));
                            if (!unidadPorMaterial.containsKey(key) || unidadPorMaterial.get(key).trim().isEmpty()) {
                                unidadPorMaterial.put(key, rs.getString("unidad_medida"));
                            }
                        }
                    }
                }
            }

            if (tablaExiste(con, "movimientos_inventario_agregados") && tablaExiste(con, "inventario_agregados")) {
                String sqlConsumoResumen = "SELECT ia.material_tipo, ia.nombre_especifico, IFNULL(ia.unidad_medida,'') AS unidad_medida, IFNULL(SUM(m.cantidad),0) AS total "
                        + "FROM movimientos_inventario_agregados m "
                        + "INNER JOIN inventario_agregados ia ON ia.id = m.inventario_agregado_id "
                        + "WHERE UPPER(IFNULL(m.tipo_movimiento,'')) = 'SALIDA_PRODUCCION' "
                        + "AND (? <= 0 OR ia.planta_id = ?) "
                        + "GROUP BY ia.material_tipo, ia.nombre_especifico, ia.unidad_medida";
                try (PreparedStatement ps = con.prepareStatement(sqlConsumoResumen)) {
                    ps.setInt(1, plantaId);
                    ps.setInt(2, plantaId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            String key = normalizarClaveMaterial(rs.getString("material_tipo"), rs.getString("nombre_especifico"));
                            BigDecimal total = valorNuloACero(rs.getBigDecimal("total"));
                            consumoPorMaterial.put(key, valorNuloACero(consumoPorMaterial.get(key)).add(total));
                            if (!unidadPorMaterial.containsKey(key) || unidadPorMaterial.get(key).trim().isEmpty()) {
                                unidadPorMaterial.put(key, rs.getString("unidad_medida"));
                            }
                        }
                    }
                }

                String sqlConsumoDiario = "SELECT DATE(m.fecha_registro) AS dia, IFNULL(SUM(m.cantidad),0) AS total "
                        + "FROM movimientos_inventario_agregados m "
                        + "INNER JOIN inventario_agregados ia ON ia.id = m.inventario_agregado_id "
                        + "WHERE UPPER(IFNULL(m.tipo_movimiento,'')) = 'SALIDA_PRODUCCION' "
                        + "AND (? <= 0 OR ia.planta_id = ?) "
                        + "AND DATE(m.fecha_registro) >= ? "
                        + "GROUP BY DATE(m.fecha_registro)";
                try (PreparedStatement ps = con.prepareStatement(sqlConsumoDiario)) {
                    ps.setInt(1, plantaId);
                    ps.setInt(2, plantaId);
                    ps.setDate(3, java.sql.Date.valueOf(inicioDiario));
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            LocalDate dia = rs.getDate("dia").toLocalDate();
                            consumoDiario.put(dia, valorNuloACero(rs.getBigDecimal("total")));
                        }
                    }
                }

                String sqlConsumoMensual = "SELECT DATE_FORMAT(m.fecha_registro, '%Y-%m') AS ym, IFNULL(SUM(m.cantidad),0) AS total "
                        + "FROM movimientos_inventario_agregados m "
                        + "INNER JOIN inventario_agregados ia ON ia.id = m.inventario_agregado_id "
                        + "WHERE UPPER(IFNULL(m.tipo_movimiento,'')) = 'SALIDA_PRODUCCION' "
                        + "AND (? <= 0 OR ia.planta_id = ?) "
                        + "AND DATE(m.fecha_registro) >= ? "
                        + "GROUP BY DATE_FORMAT(m.fecha_registro, '%Y-%m')";
                try (PreparedStatement ps = con.prepareStatement(sqlConsumoMensual)) {
                    ps.setInt(1, plantaId);
                    ps.setInt(2, plantaId);
                    ps.setDate(3, java.sql.Date.valueOf(inicioMensual));
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            consumoMensual.put(rs.getString("ym"), valorNuloACero(rs.getBigDecimal("total")));
                        }
                    }
                }

                String sqlDieselMovs = "SELECT m.id, m.nota_venta_id, m.formula_id, m.cantidad, m.fecha_registro, IFNULL(m.observaciones,'') AS observaciones, "
                        + "nv.id AS nv_id, LOWER(IFNULL(nv.estatus,'')) AS nv_estatus, LOWER(IFNULL(nv.estado_venta,'')) AS nv_estado "
                        + "FROM movimientos_inventario_agregados m "
                        + "INNER JOIN inventario_agregados ia ON ia.id = m.inventario_agregado_id "
                        + "LEFT JOIN notas_ventas nv ON nv.id = m.nota_venta_id "
                        + "WHERE UPPER(IFNULL(m.tipo_movimiento,'')) = 'SALIDA_PRODUCCION' "
                        + "AND (? <= 0 OR ia.planta_id = ?) "
                        + "AND (UPPER(IFNULL(ia.material_tipo,'')) LIKE '%DIESEL%' OR UPPER(IFNULL(ia.nombre_especifico,'')) LIKE '%DIESEL%') "
                        + "ORDER BY m.fecha_registro DESC";
                try (PreparedStatement ps = con.prepareStatement(sqlDieselMovs)) {
                    ps.setInt(1, plantaId);
                    ps.setInt(2, plantaId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            BigDecimal cantidad = valorNuloACero(rs.getBigDecimal("cantidad"));
                            boolean tieneNota = rs.getObject("nv_id") != null;
                            String estatus = rs.getString("nv_estatus");
                            String estadoVenta = rs.getString("nv_estado");
                            boolean notaValida = tieneNota
                                    && (estatus == null || !estatus.startsWith("cotiz"))
                                    && (estadoVenta == null || !estadoVenta.contains("pendiente"));

                            if (notaValida) {
                                dieselConsumoJustificado = dieselConsumoJustificado.add(cantidad);
                            } else {
                                dieselConsumoNoJustificado = dieselConsumoNoJustificado.add(cantidad);
                                Map<String, Object> an = new LinkedHashMap<>();
                                an.put("movimientoId", rs.getInt("id"));
                                an.put("notaVentaId", rs.getObject("nota_venta_id"));
                                an.put("formulaId", rs.getObject("formula_id"));
                                an.put("cantidad", cantidad);
                                an.put("fecha", rs.getTimestamp("fecha_registro"));
                                an.put("observaciones", rs.getString("observaciones"));
                                an.put("motivo", !tieneNota ? "Sin nota de venta vinculada" : "Nota no finalizada/sin justificar");
                                dieselAnomalias.add(an);
                            }
                        }
                    }
                }
            }
        }

        Set<String> materialKeys = new TreeSet<>();
        materialKeys.addAll(entradasPorMaterial.keySet());
        materialKeys.addAll(consumoPorMaterial.keySet());
        materialKeys.addAll(stockPorMaterial.keySet());

        List<Map<String, Object>> resumenMateriales = new ArrayList<>();
        BigDecimal totalEntradas = BigDecimal.ZERO;
        BigDecimal totalConsumos = BigDecimal.ZERO;
        BigDecimal totalStock = BigDecimal.ZERO;
        for (String key : materialKeys) {
            BigDecimal entradas = valorNuloACero(entradasPorMaterial.get(key));
            BigDecimal consumo = valorNuloACero(consumoPorMaterial.get(key));
            BigDecimal stock = valorNuloACero(stockPorMaterial.get(key));
            BigDecimal neto = entradas.subtract(consumo);
            totalEntradas = totalEntradas.add(entradas);
            totalConsumos = totalConsumos.add(consumo);
            totalStock = totalStock.add(stock);

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("materialKey", key);
            row.put("material", presentarMaterial(key));
            row.put("unidad", unidadPorMaterial.getOrDefault(key, ""));
            row.put("entradas", entradas);
            row.put("consumos", consumo);
            row.put("neto", neto);
            row.put("stockActual", stock);
            resumenMateriales.add(row);
        }

        List<Map<String, Object>> serieDiaria = new ArrayList<>();
        for (LocalDate d = inicioDiario; !d.isAfter(hoy); d = d.plusDays(1)) {
            BigDecimal ent = valorNuloACero(entradasDiarias.get(d));
            BigDecimal con = valorNuloACero(consumoDiario.get(d));
            Map<String, Object> p = new LinkedHashMap<>();
            p.put("fecha", d.toString());
            p.put("entradas", ent);
            p.put("consumos", con);
            p.put("neto", ent.subtract(con));
            serieDiaria.add(p);
        }

        List<Map<String, Object>> serieMensual = new ArrayList<>();
        LocalDate cursorMes = inicioMensual;
        for (int i = 0; i < 12; i++) {
            String ym = String.format("%04d-%02d", cursorMes.getYear(), cursorMes.getMonthValue());
            BigDecimal ent = valorNuloACero(entradasMensuales.get(ym));
            BigDecimal con = valorNuloACero(consumoMensual.get(ym));
            Map<String, Object> p = new LinkedHashMap<>();
            p.put("mes", ym);
            p.put("entradas", ent);
            p.put("consumos", con);
            p.put("neto", ent.subtract(con));
            serieMensual.add(p);
            cursorMes = cursorMes.plusMonths(1);
        }

        Map<String, Object> diesel = new LinkedHashMap<>();
        diesel.put("entradas", dieselEntradas);
        diesel.put("consumoJustificado", dieselConsumoJustificado);
        diesel.put("consumoNoJustificado", dieselConsumoNoJustificado);
        diesel.put("faltanteEstimado", dieselConsumoNoJustificado.max(BigDecimal.ZERO));
        diesel.put("anomalias", dieselAnomalias);

        Map<String, Object> resumen = new LinkedHashMap<>();
        resumen.put("totalEntradas", totalEntradas);
        resumen.put("totalConsumos", totalConsumos);
        resumen.put("totalStock", totalStock);
        resumen.put("materialesMonitoreados", resumenMateriales.size());

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("resumen", resumen);
        out.put("resumenMateriales", resumenMateriales);
        out.put("serieDiaria", serieDiaria);
        out.put("serieMensual", serieMensual);
        out.put("diesel", diesel);
        return out;
    }

    private Map<String, Object> construirAnaliticaControlAgregadosReal(int plantaId) throws SQLException {
        Map<String, BigDecimal> entradasPorMaterial = new LinkedHashMap<>();
        Map<String, BigDecimal> consumoPorMaterial = new LinkedHashMap<>();
        Map<String, BigDecimal> stockPorMaterial = new LinkedHashMap<>();
        Map<LocalDate, Integer> entradasDiarias = new LinkedHashMap<>();
        Map<LocalDate, Integer> consumoDiario = new LinkedHashMap<>();
        Map<String, Integer> entradasMensuales = new LinkedHashMap<>();
        Map<String, Integer> consumoMensual = new LinkedHashMap<>();
        List<Map<String, Object>> dieselAnomalias = new ArrayList<>();
        LocalDate hoy = LocalDate.now();
        LocalDate inicioDiario = hoy.minusDays(29);
        LocalDate inicioMensual = hoy.minusMonths(11).withDayOfMonth(1);
        BigDecimal dieselEntradas = BigDecimal.ZERO;
        BigDecimal dieselConsumoJustificado = BigDecimal.ZERO;
        BigDecimal dieselConsumoNoJustificado = BigDecimal.ZERO;
        int materialesBajoReorden = 0;

        try (Connection con = conexion.getDataSource().getConnection()) {
            if (tablaExiste(con, "notas_suministro")) {
                String sqlEntradasResumen = "SELECT material_tipo, nombre_especifico, IFNULL(unidad_medida,'') AS unidad_medida, IFNULL(SUM(cantidad),0) AS total "
                        + "FROM notas_suministro WHERE (? <= 0 OR planta_id = ?) GROUP BY material_tipo, nombre_especifico, unidad_medida";
                try (PreparedStatement ps = con.prepareStatement(sqlEntradasResumen)) {
                    ps.setInt(1, plantaId);
                    ps.setInt(2, plantaId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            String key = componerClaveMaterialUnidad(rs.getString("material_tipo"), rs.getString("nombre_especifico"), rs.getString("unidad_medida"));
                            BigDecimal total = valorNuloACero(rs.getBigDecimal("total"));
                            entradasPorMaterial.put(key, valorNuloACero(entradasPorMaterial.get(key)).add(total));
                        }
                    }
                }

                String sqlEntradasDiarias = "SELECT DATE(fecha_registro) AS dia, COUNT(*) AS total "
                        + "FROM notas_suministro WHERE (? <= 0 OR planta_id = ?) AND DATE(fecha_registro) >= ? "
                        + "GROUP BY DATE(fecha_registro)";
                try (PreparedStatement ps = con.prepareStatement(sqlEntradasDiarias)) {
                    ps.setInt(1, plantaId);
                    ps.setInt(2, plantaId);
                    ps.setDate(3, java.sql.Date.valueOf(inicioDiario));
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            entradasDiarias.put(rs.getDate("dia").toLocalDate(), rs.getInt("total"));
                        }
                    }
                }

                String sqlEntradasMensuales = "SELECT DATE_FORMAT(fecha_registro, '%Y-%m') AS ym, COUNT(*) AS total "
                        + "FROM notas_suministro WHERE (? <= 0 OR planta_id = ?) AND DATE(fecha_registro) >= ? "
                        + "GROUP BY DATE_FORMAT(fecha_registro, '%Y-%m')";
                try (PreparedStatement ps = con.prepareStatement(sqlEntradasMensuales)) {
                    ps.setInt(1, plantaId);
                    ps.setInt(2, plantaId);
                    ps.setDate(3, java.sql.Date.valueOf(inicioMensual));
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            entradasMensuales.put(rs.getString("ym"), rs.getInt("total"));
                        }
                    }
                }

                String sqlDieselEntradas = "SELECT IFNULL(SUM(cantidad),0) AS total FROM notas_suministro "
                        + "WHERE (? <= 0 OR planta_id = ?) "
                        + "AND (UPPER(IFNULL(material_tipo,'')) LIKE '%DIESEL%' OR UPPER(IFNULL(nombre_especifico,'')) LIKE '%DIESEL%')";
                try (PreparedStatement ps = con.prepareStatement(sqlDieselEntradas)) {
                    ps.setInt(1, plantaId);
                    ps.setInt(2, plantaId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) dieselEntradas = valorNuloACero(rs.getBigDecimal("total"));
                    }
                }
            }

            if (tablaExiste(con, "inventario_agregados")) {
                String sqlStock = "SELECT material_tipo, nombre_especifico, IFNULL(unidad_medida,'') AS unidad_medida, IFNULL(SUM(cantidad),0) AS total "
                        + "FROM inventario_agregados WHERE (? <= 0 OR planta_id = ?) GROUP BY material_tipo, nombre_especifico, unidad_medida";
                try (PreparedStatement ps = con.prepareStatement(sqlStock)) {
                    ps.setInt(1, plantaId);
                    ps.setInt(2, plantaId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            String key = componerClaveMaterialUnidad(rs.getString("material_tipo"), rs.getString("nombre_especifico"), rs.getString("unidad_medida"));
                            BigDecimal total = valorNuloACero(rs.getBigDecimal("total"));
                            stockPorMaterial.put(key, valorNuloACero(stockPorMaterial.get(key)).add(total));
                        }
                    }
                }
                if (tablaTieneColumna(con, "inventario_agregados", "punto_reorden")) {
                    String sqlBajoReorden = "SELECT COUNT(*) AS total FROM inventario_agregados "
                            + "WHERE (? <= 0 OR planta_id = ?) AND cantidad <= IFNULL(punto_reorden,0)";
                    try (PreparedStatement ps = con.prepareStatement(sqlBajoReorden)) {
                        ps.setInt(1, plantaId);
                        ps.setInt(2, plantaId);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) materialesBajoReorden = rs.getInt("total");
                        }
                    }
                }
            }

            if (tablaExiste(con, "movimientos_inventario_agregados") && tablaExiste(con, "inventario_agregados")) {
                String sqlConsumoResumen = "SELECT ia.material_tipo, ia.nombre_especifico, IFNULL(ia.unidad_medida,'') AS unidad_medida, IFNULL(SUM(m.cantidad),0) AS total "
                        + "FROM movimientos_inventario_agregados m INNER JOIN inventario_agregados ia ON ia.id = m.inventario_agregado_id "
                        + "WHERE UPPER(IFNULL(m.tipo_movimiento,'')) = 'SALIDA_PRODUCCION' AND (? <= 0 OR ia.planta_id = ?) "
                        + "GROUP BY ia.material_tipo, ia.nombre_especifico, ia.unidad_medida";
                try (PreparedStatement ps = con.prepareStatement(sqlConsumoResumen)) {
                    ps.setInt(1, plantaId);
                    ps.setInt(2, plantaId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            String key = componerClaveMaterialUnidad(rs.getString("material_tipo"), rs.getString("nombre_especifico"), rs.getString("unidad_medida"));
                            BigDecimal total = valorNuloACero(rs.getBigDecimal("total"));
                            consumoPorMaterial.put(key, valorNuloACero(consumoPorMaterial.get(key)).add(total));
                        }
                    }
                }

                String sqlConsumoDiario = "SELECT DATE(m.fecha_registro) AS dia, COUNT(*) AS total "
                        + "FROM movimientos_inventario_agregados m INNER JOIN inventario_agregados ia ON ia.id = m.inventario_agregado_id "
                        + "WHERE UPPER(IFNULL(m.tipo_movimiento,'')) = 'SALIDA_PRODUCCION' AND (? <= 0 OR ia.planta_id = ?) "
                        + "AND DATE(m.fecha_registro) >= ? GROUP BY DATE(m.fecha_registro)";
                try (PreparedStatement ps = con.prepareStatement(sqlConsumoDiario)) {
                    ps.setInt(1, plantaId);
                    ps.setInt(2, plantaId);
                    ps.setDate(3, java.sql.Date.valueOf(inicioDiario));
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            consumoDiario.put(rs.getDate("dia").toLocalDate(), rs.getInt("total"));
                        }
                    }
                }

                String sqlConsumoMensual = "SELECT DATE_FORMAT(m.fecha_registro, '%Y-%m') AS ym, COUNT(*) AS total "
                        + "FROM movimientos_inventario_agregados m INNER JOIN inventario_agregados ia ON ia.id = m.inventario_agregado_id "
                        + "WHERE UPPER(IFNULL(m.tipo_movimiento,'')) = 'SALIDA_PRODUCCION' AND (? <= 0 OR ia.planta_id = ?) "
                        + "AND DATE(m.fecha_registro) >= ? GROUP BY DATE_FORMAT(m.fecha_registro, '%Y-%m')";
                try (PreparedStatement ps = con.prepareStatement(sqlConsumoMensual)) {
                    ps.setInt(1, plantaId);
                    ps.setInt(2, plantaId);
                    ps.setDate(3, java.sql.Date.valueOf(inicioMensual));
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            consumoMensual.put(rs.getString("ym"), rs.getInt("total"));
                        }
                    }
                }

                String sqlDieselMovs = "SELECT m.id, m.nota_venta_id, m.formula_id, m.cantidad, m.fecha_registro, IFNULL(m.observaciones,'') AS observaciones, "
                        + "nv.id AS nv_id, LOWER(IFNULL(nv.estatus,'')) AS nv_estatus, LOWER(IFNULL(nv.estado_venta,'')) AS nv_estado "
                        + "FROM movimientos_inventario_agregados m INNER JOIN inventario_agregados ia ON ia.id = m.inventario_agregado_id "
                        + "LEFT JOIN notas_ventas nv ON nv.id = m.nota_venta_id "
                        + "WHERE UPPER(IFNULL(m.tipo_movimiento,'')) = 'SALIDA_PRODUCCION' AND (? <= 0 OR ia.planta_id = ?) "
                        + "AND (UPPER(IFNULL(ia.material_tipo,'')) LIKE '%DIESEL%' OR UPPER(IFNULL(ia.nombre_especifico,'')) LIKE '%DIESEL%') "
                        + "ORDER BY m.fecha_registro DESC";
                try (PreparedStatement ps = con.prepareStatement(sqlDieselMovs)) {
                    ps.setInt(1, plantaId);
                    ps.setInt(2, plantaId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            BigDecimal cantidad = valorNuloACero(rs.getBigDecimal("cantidad"));
                            boolean tieneNota = rs.getObject("nv_id") != null;
                            String estatus = rs.getString("nv_estatus");
                            String estadoVenta = rs.getString("nv_estado");
                            boolean notaValida = tieneNota
                                    && (estatus == null || !estatus.startsWith("cotiz"))
                                    && (estatus == null || !estatus.startsWith("cancel"))
                                    && (estadoVenta == null || !estadoVenta.contains("pendiente para venta"))
                                    && (estadoVenta == null || !estadoVenta.startsWith("cotiz"))
                                    && (estadoVenta == null || !estadoVenta.startsWith("cancel"));
                            if (notaValida) {
                                dieselConsumoJustificado = dieselConsumoJustificado.add(cantidad);
                            } else {
                                dieselConsumoNoJustificado = dieselConsumoNoJustificado.add(cantidad);
                                Map<String, Object> an = new LinkedHashMap<>();
                                an.put("movimientoId", rs.getInt("id"));
                                an.put("notaVentaId", rs.getObject("nota_venta_id"));
                                an.put("formulaId", rs.getObject("formula_id"));
                                an.put("cantidad", cantidad);
                                an.put("fecha", rs.getTimestamp("fecha_registro"));
                                an.put("observaciones", rs.getString("observaciones"));
                                an.put("motivo", !tieneNota ? "Sin nota de venta vinculada" : "Nota no finalizada o cancelada");
                                dieselAnomalias.add(an);
                            }
                        }
                    }
                }
            }
        }

        Set<String> materialKeys = new TreeSet<>();
        materialKeys.addAll(entradasPorMaterial.keySet());
        materialKeys.addAll(consumoPorMaterial.keySet());
        materialKeys.addAll(stockPorMaterial.keySet());

        List<Map<String, Object>> resumenMateriales = new ArrayList<>();
        int materialesConStock = 0;
        for (String key : materialKeys) {
            BigDecimal entradas = valorNuloACero(entradasPorMaterial.get(key));
            BigDecimal consumo = valorNuloACero(consumoPorMaterial.get(key));
            BigDecimal stock = valorNuloACero(stockPorMaterial.get(key));
            if (stock.compareTo(BigDecimal.ZERO) > 0) materialesConStock++;
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("materialKey", materialDesdeClaveUnidad(key));
            row.put("materialUnidadKey", key);
            row.put("material", presentarMaterial(materialDesdeClaveUnidad(key)));
            row.put("unidad", unidadDesdeClaveUnidad(key));
            row.put("entradas", entradas);
            row.put("consumos", consumo);
            row.put("neto", entradas.subtract(consumo));
            row.put("stockActual", stock);
            resumenMateriales.add(row);
        }

        int movimientosEntradas30d = 0;
        int movimientosConsumos30d = 0;
        List<Map<String, Object>> serieDiaria = new ArrayList<>();
        for (LocalDate d = inicioDiario; !d.isAfter(hoy); d = d.plusDays(1)) {
            int ent = entradasDiarias.containsKey(d) ? entradasDiarias.get(d) : 0;
            int con = consumoDiario.containsKey(d) ? consumoDiario.get(d) : 0;
            movimientosEntradas30d += ent;
            movimientosConsumos30d += con;
            Map<String, Object> p = new LinkedHashMap<>();
            p.put("fecha", d.toString());
            p.put("entradas", ent);
            p.put("consumos", con);
            p.put("neto", ent - con);
            serieDiaria.add(p);
        }

        List<Map<String, Object>> serieMensual = new ArrayList<>();
        LocalDate cursorMes = inicioMensual;
        for (int i = 0; i < 12; i++) {
            String ym = String.format("%04d-%02d", cursorMes.getYear(), cursorMes.getMonthValue());
            int ent = entradasMensuales.containsKey(ym) ? entradasMensuales.get(ym) : 0;
            int con = consumoMensual.containsKey(ym) ? consumoMensual.get(ym) : 0;
            Map<String, Object> p = new LinkedHashMap<>();
            p.put("mes", ym);
            p.put("entradas", ent);
            p.put("consumos", con);
            p.put("neto", ent - con);
            serieMensual.add(p);
            cursorMes = cursorMes.plusMonths(1);
        }

        Map<String, Object> resumen = new LinkedHashMap<>();
        resumen.put("movimientosEntradas30d", movimientosEntradas30d);
        resumen.put("movimientosConsumos30d", movimientosConsumos30d);
        resumen.put("materialesMonitoreados", resumenMateriales.size());
        resumen.put("materialesConStock", materialesConStock);
        resumen.put("materialesBajoReorden", materialesBajoReorden);

        Map<String, Object> diesel = new LinkedHashMap<>();
        diesel.put("entradas", dieselEntradas);
        diesel.put("consumoJustificado", dieselConsumoJustificado);
        diesel.put("consumoNoJustificado", dieselConsumoNoJustificado);
        diesel.put("faltanteEstimado", dieselConsumoNoJustificado.max(BigDecimal.ZERO));
        diesel.put("anomalias", dieselAnomalias);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("resumen", resumen);
        out.put("resumenMateriales", resumenMateriales);
        out.put("serieDiaria", serieDiaria);
        out.put("serieMensual", serieMensual);
        out.put("diesel", diesel);
        return out;
    }

    private BigDecimal valorNuloACero(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }

    private boolean tablaExiste(Connection con, String tabla) throws SQLException {
        String sql = "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tabla);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private boolean tablaTieneColumna(Connection con, String tabla, String columna) throws SQLException {
        String sql = "SELECT COUNT(*) FROM information_schema.columns "
                + "WHERE table_schema = DATABASE() AND table_name = ? AND column_name = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tabla);
            ps.setString(2, columna);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private String componerClaveMaterialUnidad(String materialTipo, String nombreEspecifico, String unidadMedida) {
        String unidad = unidadMedida == null ? "" : unidadMedida.trim().toLowerCase(Locale.ROOT);
        return normalizarClaveMaterial(materialTipo, nombreEspecifico) + "|" + unidad;
    }

    private String materialDesdeClaveUnidad(String key) {
        if (key == null) return "";
        int idx = key.indexOf('|');
        return idx >= 0 ? key.substring(0, idx) : key;
    }

    private String unidadDesdeClaveUnidad(String key) {
        if (key == null) return "";
        int idx = key.indexOf('|');
        return idx >= 0 ? key.substring(idx + 1) : "";
    }

    private String normalizarClaveMaterial(String materialTipo, String nombreEspecifico) {
        String bruto = (materialTipo == null ? "" : materialTipo) + " " + (nombreEspecifico == null ? "" : nombreEspecifico);
        String norm = bruto.toUpperCase(Locale.ROOT).replace('-', '_').replace('/', '_').replace(' ', '_');
        while (norm.contains("__")) {
            norm = norm.replace("__", "_");
        }
        if (norm.contains("GRAVA_3_4")) return "GRAVA_3_4";
        if (norm.contains("GRAVA_3_8")) return "GRAVA_3_8";
        if (norm.contains("DIESEL")) return "DIESEL";
        if (norm.contains("D46")) return "D46";
        if (norm.contains("B19")) return "B19";
        if (norm.contains("POLVO")) return "ARENA";
        if (norm.contains("ARENA")) return "ARENA";
        if (norm.contains("GRAVA")) return "GRAVA";
        if (norm.contains("CEMENTO")) return "CEMENTO";
        if (norm.contains("AGUA")) return "AGUA";
        if (norm.contains("FIBRA") && norm.contains("POLIPROP")) return "ADITIVO1";
        if (norm.contains("IMPERMEABIL")) return "ADITIVO2";
        if (norm.contains("ADITIVO_1") || norm.contains("ADITIVO1")) return "ADITIVO1";
        if (norm.contains("ADITIVO_2") || norm.contains("ADITIVO2")) return "ADITIVO2";
        if (norm.contains("ADITIVO_3") || norm.contains("ADITIVO3")) return "ADITIVO3";
        norm = norm.replaceAll("^_+", "").replaceAll("_+$", "");
        return norm.isEmpty() ? "SIN_CLASIFICAR" : norm;
    }

    private String nombreCanonicoMaterial(String materialTipoCanonico) {
        if (materialTipoCanonico == null) return "SIN_CLASIFICAR";
        switch (materialTipoCanonico) {
            case "ARENA":
                return "POLVO";
            case "ADITIVO1":
                return "FIBRA DE POLIPROPILENO";
            case "ADITIVO2":
                return "IMPERMEABILIZANTE INTEGRAL";
            case "GRAVA_3_4":
                return "GRAVA 3/4";
            case "GRAVA_3_8":
                return "GRAVA 3/8";
            default:
                return materialTipoCanonico;
        }
    }

    private String presentarMaterial(String key) {
        if (key == null || key.trim().isEmpty()) return "Sin clasificar";
        if ("GRAVA_3_4".equals(key)) return "Grava 3/4";
        if ("GRAVA_3_8".equals(key)) return "Grava 3/8";
        if ("ADITIVO1".equals(key)) return "Aditivo 1";
        if ("ADITIVO2".equals(key)) return "Aditivo 2";
        if ("ADITIVO3".equals(key)) return "Aditivo 3";
        String[] partes = key.toLowerCase(Locale.ROOT).split("_");
        StringBuilder out = new StringBuilder();
        for (String p : partes) {
            if (p == null || p.isEmpty()) continue;
            if (out.length() > 0) out.append(" ");
            out.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1));
        }
        return out.toString();
    }

    private List<Map<String, Object>> construirResumenConcreteras(Integer plantaFiltro) throws SQLException {
        List<Map<String, Object>> lista = new ArrayList<>();
        String ventaReal = condicionVentaRealSql("n");
        String pedidoActivo = condicionPedidoActivoSql("n");
        try (Connection con = conexion.getDataSource().getConnection()) {
            boolean cRfc = tablaTieneColumna(con, "concreteras", "rfc");
            boolean tieneMant = tablaExiste(con, "mantenimientos_preventivos")
                    && tablaExiste(con, "unidades_moviles")
                    && tablaTieneColumna(con, "unidades_moviles", "planta");
            String sql = "SELECT c.id, c.nombre, c.direccion, c.telefono, c.correo, c.produccion_diaria, c.num_trabajadores, "
                    + "c.num_camiones, c.hora_apertura, c.hora_cierre, c.responsable, c.telefono_responsable, "
                    + (cRfc ? "c.rfc" : "''") + " AS rfc, "
                    + "IFNULL(prod_hoy.total_m3,0) AS produccion_hoy, "
                    + "IFNULL(ped_act.total,0) AS ordenes_activas, "
                    + "IFNULL(rem_mes.total,0) AS remisiones_mes, "
                    + "IFNULL(ven_mes.total,0) AS ventas_mes, "
                    + (tieneMant ? "IFNULL(mant.total,0)" : "0") + " AS mantenimientos_pendientes "
                    + "FROM concreteras c "
                    + "LEFT JOIN ("
                    + "  SELECT n.planta_id, IFNULL(SUM(r.cantidad),0) AS total_m3 "
                    + "  FROM remisiones r INNER JOIN notas_ventas n ON n.id = r.nota_venta_id "
                    + "  WHERE DATE(r.fecha_entrega) = CURDATE() AND " + ventaReal
                    + "  GROUP BY n.planta_id"
                    + ") prod_hoy ON prod_hoy.planta_id = c.id "
                    + "LEFT JOIN ("
                    + "  SELECT n.planta_id, COUNT(*) AS total "
                    + "  FROM notas_ventas n WHERE " + pedidoActivo
                    + "  GROUP BY n.planta_id"
                    + ") ped_act ON ped_act.planta_id = c.id "
                    + "LEFT JOIN ("
                    + "  SELECT n.planta_id, COUNT(*) AS total "
                    + "  FROM remisiones r INNER JOIN notas_ventas n ON n.id = r.nota_venta_id "
                    + "  WHERE DATE_FORMAT(r.fecha_entrega, '%Y-%m') = DATE_FORMAT(CURDATE(), '%Y-%m') AND " + ventaReal
                    + "  GROUP BY n.planta_id"
                    + ") rem_mes ON rem_mes.planta_id = c.id "
                    + "LEFT JOIN ("
                    + "  SELECT n.planta_id, COUNT(*) AS total "
                    + "  FROM notas_ventas n WHERE DATE_FORMAT(n.fecha, '%Y-%m') = DATE_FORMAT(CURDATE(), '%Y-%m') "
                    + "  AND " + ventaReal
                    + "  GROUP BY n.planta_id"
                    + ") ven_mes ON ven_mes.planta_id = c.id "
                    + (tieneMant
                        ? ("LEFT JOIN ("
                        + "  SELECT u.planta, COUNT(*) AS total "
                        + "  FROM mantenimientos_preventivos mp INNER JOIN unidades_moviles u ON u.id = mp.unidad_id "
                        + "  WHERE UPPER(IFNULL(mp.estatus,'')) NOT IN ('COMPLETADO','CERRADO','REALIZADO') "
                        + "  GROUP BY u.planta"
                        + ") mant ON mant.planta = c.id ")
                        : "")
                    + "WHERE (? IS NULL OR ? <= 0 OR c.id = ?) "
                    + "ORDER BY c.id ASC";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, plantaFiltro);
            ps.setObject(2, plantaFiltro);
            ps.setObject(3, plantaFiltro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BigDecimal metaDiaria = BigDecimal.valueOf(rs.getDouble("produccion_diaria"));
                    BigDecimal produccionHoy = valorNuloACero(rs.getBigDecimal("produccion_hoy"));
                    int ordenesActivas = rs.getInt("ordenes_activas");
                    int remisionesMes = rs.getInt("remisiones_mes");
                    int ventasMes = rs.getInt("ventas_mes");
                    int mantenimientosPendientes = rs.getInt("mantenimientos_pendientes");
                    double capacidadPct = metaDiaria.compareTo(BigDecimal.ZERO) > 0
                            ? produccionHoy.multiply(new BigDecimal("100")).divide(metaDiaria, 2, RoundingMode.HALF_UP).doubleValue()
                            : 0d;
                    String estadoOperacion;
                    if (produccionHoy.compareTo(BigDecimal.ZERO) > 0 || ordenesActivas > 0) {
                        estadoOperacion = "ACTIVA";
                    } else if (mantenimientosPendientes > 0) {
                        estadoOperacion = "MANTENIMIENTO";
                    } else if (ventasMes > 0 || remisionesMes > 0) {
                        estadoOperacion = "ACTIVA";
                    } else {
                        estadoOperacion = "INACTIVA";
                    }

                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getInt("id"));
                    row.put("nombre", rs.getString("nombre"));
                    row.put("rfc", rs.getString("rfc"));
                    row.put("direccion", rs.getString("direccion"));
                    row.put("telefono", rs.getString("telefono"));
                    row.put("correo", rs.getString("correo"));
                    row.put("produccionDiaria", metaDiaria);
                    row.put("numTrabajadores", rs.getInt("num_trabajadores"));
                    row.put("numCamiones", rs.getInt("num_camiones"));
                    row.put("horaApertura", rs.getString("hora_apertura"));
                    row.put("horaCierre", rs.getString("hora_cierre"));
                    row.put("responsable", rs.getString("responsable"));
                    row.put("telefonoResponsable", rs.getString("telefono_responsable"));
                    row.put("produccionHoy", produccionHoy);
                    row.put("ordenesActivas", ordenesActivas);
                    row.put("remisionesMes", remisionesMes);
                    row.put("ventasMes", ventasMes);
                    row.put("mantenimientosPendientes", mantenimientosPendientes);
                    row.put("capacidadPct", capacidadPct);
                    row.put("estadoOperacion", estadoOperacion);
                    row.put("estado", estadoOperacion);
                    lista.add(row);
                }
            }
            }
        }
        return lista;
    }

    private String condicionVentaRealSql(String alias) {
        String ref = (alias == null || alias.trim().isEmpty()) ? "" : alias.trim() + ".";
        return "LOWER(IFNULL(" + ref + "estatus,'')) NOT LIKE 'cotiz%' "
                + "AND LOWER(IFNULL(" + ref + "estatus,'')) NOT LIKE 'cancel%' "
                + "AND LOWER(IFNULL(" + ref + "estatus,'')) NOT LIKE 'rechaz%' "
                + "AND LOWER(IFNULL(" + ref + "estado_venta,'')) NOT LIKE '%pendiente para venta%' "
                + "AND LOWER(IFNULL(" + ref + "estado_venta,'')) NOT LIKE 'cotiz%' "
                + "AND LOWER(IFNULL(" + ref + "estado_venta,'')) NOT LIKE 'cancel%' "
                + "AND LOWER(IFNULL(" + ref + "estado_venta,'')) NOT LIKE 'rechaz%'";
    }

    private String condicionPedidoActivoSql(String alias) {
        String ref = (alias == null || alias.trim().isEmpty()) ? "" : alias.trim() + ".";
        return condicionVentaRealSql(alias)
                + " AND LOWER(IFNULL(" + ref + "estatus,'')) NOT IN ('suministrada','facturada') "
                + "AND LOWER(IFNULL(" + ref + "estado_venta,'')) NOT LIKE '%finalizada%' "
                + "AND LOWER(IFNULL(" + ref + "estado_venta,'')) NOT LIKE '%pagada%' "
                + "AND LOWER(IFNULL(" + ref + "estado_venta,'')) NOT LIKE '%completad%'";
    }

    @GetMapping("/admin/dashboard")
    public String mostrarDashboardAdmin(HttpSession session) {
        if (!validarSesionYRol(session, "ADMIN")) {
            return "redirect:/";
        }
        return "redirect:/app?m=admin_dashboard";
    }

    /**
     * GestiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n de pedidos del sistema Permite visualizar todos los pedidos
     * realizados
     */
    @GetMapping("/admin/pedidos")
    public String mostrarPedidos(Model model, HttpSession session) {
        if (!validarSesionYRol(session, "ADMIN")) {
            return "redirect:/";
        }

        PedidoDAO pedidoDAO = new PedidoDAO();
        List<Pedido> listaPedidos = pedidoDAO.obtenerTodos();
        model.addAttribute("listaPedidos", listaPedidos);
        return "redirect:/app?m=admin_pedidos";
    }

    /**
     * Exporta pedidos en formato PDF o Excel
     */
    @GetMapping("/admin/exportarPedidos")
    public void exportarPedidos(@RequestParam("formato") String formato,
            HttpServletResponse response,
            HttpSession session) throws IOException {

        if (!validarSesionYRol(session, "ADMIN")) {
            response.sendRedirect("/");
            return;
        }

        PedidoDAO pedidoDAO = new PedidoDAO();
        List<Pedido> listaPedidos = pedidoDAO.obtenerTodos();

        if ("pdf".equalsIgnoreCase(formato)) {
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=pedidos.pdf");
            PedidoExporterPDF exporterPDF = new PedidoExporterPDF();
            exporterPDF.exportar(listaPedidos, response.getOutputStream());
        } else if ("excel".equalsIgnoreCase(formato)) {
            response.setContentType("text/csv; charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=pedidos.csv");
            PedidoExporterExcel exporterExcel = new PedidoExporterExcel();
            exporterExcel.exportar(listaPedidos, response.getOutputStream());
        }
    }

    // ==================== CRUD PEDIDOS ====================
    @PostMapping("/admin/pedidos/agregar")
    @ResponseBody
    public Map<String, Object> agregarPedido(@RequestBody Map<String, Object> data, HttpSession session) {
        Map<String, Object> resp = new HashMap<>();
        try {
            Pedido p = new Pedido();
            p.setCliente((String) data.get("cliente"));
            p.setCantidad(Double.parseDouble(data.get("cantidad").toString()));
            p.setFecha(java.sql.Date.valueOf((String) data.get("fecha")));
            p.setEstado("PENDIENTE");

            boolean ok = new PedidoDAO().insertar(p); // Debes crear este mÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©todo en el DAO
            resp.put("success", ok);
            resp.put("message", ok ? "Pedido creado" : "Error al guardar");
        } catch (Exception e) {
            resp.put("success", false);
            resp.put("message", e.getMessage());
        }
        return resp;
    }

    @PostMapping("/admin/pedidos/actualizar")
    @ResponseBody
    public Map<String, Object> actualizarPedido(@RequestBody Map<String, Object> data) {
        Map<String, Object> resp = new HashMap<>();
        try {
            Pedido p = new Pedido();
            p.setId(Integer.parseInt(data.get("id").toString()));
            p.setEstado((String) data.get("estado"));
            p.setCantidad(Double.parseDouble(data.get("cantidad").toString()));

            boolean ok = new PedidoDAO().actualizarEstado(p); // Debes crear este mÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©todo en el DAO
            resp.put("success", ok);
        } catch (Exception e) {
            resp.put("success", false);
        }
        return resp;
    }

    @PostMapping("/admin/pedidos/eliminar")
    @ResponseBody
    public Map<String, Object> eliminarPedido(@RequestBody Map<String, Object> data) {
        Map<String, Object> resp = new HashMap<>();
        int id = Integer.parseInt(data.get("id").toString());
        boolean ok = new PedidoDAO().eliminar(id); // Debes crear este mÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©todo en el DAO
        resp.put("success", ok);
        return resp;
    }

    /**
     * GestiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n de clientes del sistema Visualiza todos los clientes registrados
     */
    @GetMapping("/admin/clientes")
    public String mostrarClientes(Model model, HttpSession session) {
        if (!validarSesionYRol(session, "ADMIN")) {
            return "redirect:/";
        }

        List<Cliente> listaClientes = clienteDAO.obtenerTodos();
        model.addAttribute("listaClientes", listaClientes);
        return "redirect:/app?m=admin_clientes";
    }
// ==================== CRUD CLIENTES ====================

    @PostMapping("/admin/clientes/agregar")
    @ResponseBody
    public Map<String, Object> agregarCliente(@RequestBody Cliente cliente, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        if (!validarSesionYRol(session, "ADMIN")) {
            response.put("success", false);
            response.put("message", "No autorizado");
            return response;
        }
        boolean ok = clienteDAO.insertarCliente(cliente);
        response.put("success", ok);
        response.put("message", ok ? "Cliente registrado correctamente" : "Error al guardar");
        return response;
    }

    @PostMapping("/admin/clientes/actualizar")
    @ResponseBody
    public Map<String, Object> actualizarCliente(@RequestBody Cliente cliente, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        if (!validarSesionYRol(session, "ADMIN")) {
            response.put("success", false);
            return response;
        }
        boolean ok = clienteDAO.actualizarCliente(cliente);
        response.put("success", ok);
        return response;
    }

    @PostMapping("/admin/clientes/eliminar")
    @ResponseBody
    public Map<String, Object> eliminarCliente(@RequestBody Map<String, Object> request, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        if (!validarSesionYRol(session, "ADMIN")) {
            response.put("success", false);
            return response;
        }
        int id = Integer.parseInt(request.get("id").toString());
        boolean ok = clienteDAO.eliminarCliente(id);
        response.put("success", ok);
        return response;
    }

    /**
     * GestiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n de usuarios del sistema Administra roles y permisos de usuarios
     */
    @GetMapping("/admin/usuarios")
    public String mostrarUsuarios(Model model, HttpSession session) {
        if (!validarSesionYRol(session, "ADMIN")) {
            return "redirect:/";
        }

        List<Users> listaUsuarios = usersDAO.obtenerTodos();
        model.addAttribute("listaUsuarios", listaUsuarios);
        return "redirect:/app?m=admin_usuarios";
    }

    @PostMapping("/admin/usuarios/agregar")
    @ResponseBody
    public Map<String, Object> agregarUsuario(@RequestBody Map<String, Object> data, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!validarSesionYRol(session, "ADMIN")) {
                response.put("success", false);
                response.put("message", "No autorizado");
                return response;
            }
            Users u = new Users();
            u.setNombre((String) data.get("nombre"));
            u.setUsername((String) data.get("username"));
            u.setCorreo((String) data.get("correo"));
            u.setPassword((String) data.get("password"));
            u.setRol((String) data.get("rol"));
            Object plantaId = data.get("plantaId");
            if (plantaId != null && !String.valueOf(plantaId).trim().isEmpty()) {
                try { u.setPlantaId(Integer.parseInt(String.valueOf(plantaId))); } catch (Exception ignore) {}
            }
            u.setActivo(true);

            boolean ok = usersDAO.agregar(u);
            response.put("success", ok);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @PostMapping("/admin/usuarios/actualizar")
    @ResponseBody
    public Map<String, Object> actualizarUsuario(@RequestBody Map<String, Object> data, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!validarSesionYRol(session, "ADMIN")) {
                response.put("success", false);
                response.put("message", "No autorizado");
                return response;
            }
            int id = Integer.parseInt(data.get("id").toString());
            Users u = usersDAO.obtenerPorId(id);
            if (u != null) {
                if (data.get("nombre") != null) u.setNombre((String) data.get("nombre"));
                if (data.get("username") != null) u.setUsername((String) data.get("username"));
                if (data.get("correo") != null) u.setCorreo((String) data.get("correo"));
                if (data.get("rol") != null) u.setRol((String) data.get("rol"));
                if (data.get("activo") != null) u.setActivo(Boolean.parseBoolean(String.valueOf(data.get("activo"))));
                Object plantaId = data.get("plantaId");
                if (plantaId != null && !String.valueOf(plantaId).trim().isEmpty()) {
                    try { u.setPlantaId(Integer.parseInt(String.valueOf(plantaId))); } catch (Exception ignore) { u.setPlantaId(null); }
                } else {
                    u.setPlantaId(null);
                }
                boolean ok = usersDAO.actualizar(u);
                response.put("success", ok);
            } else {
                response.put("success", false);
                response.put("message", "Usuario no encontrado");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @PostMapping("/admin/usuarios/cambiarPassword")
    @ResponseBody
    public Map<String, Object> cambiarPassword(@RequestBody Map<String, Object> data, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!validarSesionYRol(session, "ADMIN")) {
                response.put("success", false);
                response.put("message", "No autorizado");
                return response;
            }
            int id = Integer.parseInt(data.get("id").toString());
            String pass = (String) data.get("password");

            boolean ok = usersDAO.cambiarContrasena(id, pass);
            response.put("success", ok);
        } catch (Exception e) {
            response.put("success", false);
        }
        return response;
    }

    @PostMapping("/admin/usuarios/eliminar")
    @ResponseBody
    public Map<String, Object> eliminarUsuario(@RequestBody Map<String, Object> request, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        if (!validarSesionYRol(session, "ADMIN")) {
            response.put("success", false);
            return response;
        }

        int id = Integer.parseInt(request.get("id").toString());
        boolean ok = usersDAO.eliminar(id);

        response.put("success", ok);
        return response;
    }

    /**
     * GESTIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN DE CONCRETERAS Administra las plantas de concreto del sistema
     */
    @GetMapping("/admin/concreteras")
    public String mostrarConcreteras2(Model model, HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "ADMIN")) {
            return "redirect:/";
        }

        List<Concreteras> lista = concreterasDAO.listarConcreteras();
        model.addAttribute("listaConcreteras", lista);
        model.addAttribute("concreteraForm", new Concreteras());
        return "redirect:/app?m=admin_concreteras";
    }

    @PostMapping("/admin/concreteras/guardar")
    public String guardarConcretera(@ModelAttribute("concreteraForm") Concreteras concretera,
            HttpSession session) throws Exception {
        if (!validarSesionYRol(session, "ADMIN")) {
            return "redirect:/";
        }

        if (concretera.getId() == 0) {
            concreterasDAO.insertarConcretera(concretera);
        } else {
            concreterasDAO.actualizarConcretera(concretera);
        }
        return "redirect:/admin/concreteras";
    }

    @GetMapping("/admin/concreteras/editar")
    public String editarConcretera(@RequestParam("id") int id,
            Model model,
            HttpSession session) throws Exception {
        if (!validarSesionYRol(session, "ADMIN")) {
            return "redirect:/";
        }

        Concreteras concretera = concreterasDAO.obtenerPorId(id);
        List<Concreteras> lista = concreterasDAO.listarConcreteras();
        model.addAttribute("listaConcreteras", lista);
        model.addAttribute("concreteraForm", concretera);
        return "redirect:/app?m=admin_concreteras";
    }

    @GetMapping("/admin/concreteras/eliminar")
    public String eliminarConcretera(@RequestParam("id") int id,
            HttpSession session) throws Exception {
        if (!validarSesionYRol(session, "ADMIN")) {
            return "redirect:/";
        }

        concreterasDAO.eliminarConcretera(id);
        return "redirect:/admin/concreteras";
    }

    /**
     * GESTIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN DE REPORTES ADMINISTRATIVOS Genera reportes personalizables del
     * sistema
     */
    @GetMapping("/admin/reportes")
    public String mostrarReportes(Model model, HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "ADMIN")) {
            return "redirect:/";
        }

        List<String> tablas = reportesDAO.obtenerTablas();
        model.addAttribute("tablas", tablas);
        model.addAttribute("concreteras", concreterasDAO.listarConcreteras());
        model.addAttribute("responsables", usersDAO.obtenerTodos());
        model.addAttribute("materiales", Arrays.asList("Concreto EstÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡ndar", "Concreto Resistente", "Concreto Ligero"));
        return "redirect:/app?m=admin_reportes";
    }

    @PostMapping("/admin/reportes/generar")
    public void generarReporte(@RequestParam("tipoReporte") String tipoReporte,
            @RequestParam(name = "concreteras", required = false) List<Integer> concreteras,
            @RequestParam(name = "responsables", required = false) List<Integer> responsables,
            @RequestParam(name = "materiales", required = false) List<String> materiales,
            @RequestParam(name = "fechaInicio", required = false) String fechaInicio,
            @RequestParam(name = "fechaFin", required = false) String fechaFin,
            @RequestParam(name = "numeroFactura", required = false) String numeroFactura,
            @RequestParam(name = "numeroVenta", required = false) String numeroVenta,
            HttpServletRequest request,
            HttpServletResponse response) throws IOException, SQLException, ParseException {

        HttpSession session = request.getSession();
        if (!validarSesionYRol(session, "ADMIN")) {
            response.sendRedirect("/");
            return;
        }

        // Convertir fechas
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date fechaInicioDate = null;
        Date fechaFinDate = null;

        try {
            if (fechaInicio != null && !fechaInicio.isEmpty()) {
                fechaInicioDate = dateFormat.parse(fechaInicio);
            }
            if (fechaFin != null && !fechaFin.isEmpty()) {
                fechaFinDate = dateFormat.parse(fechaFin);
            }
        } catch (ParseException e) {
            throw new IllegalArgumentException("Formato de fecha invÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡lido. Use yyyy-MM-dd");
        }

        // Validar fechas
        if ((fechaInicioDate != null && fechaFinDate == null)
                || (fechaInicioDate == null && fechaFinDate != null)) {
            throw new IllegalArgumentException("Debe proporcionar ambas fechas o ninguna");
        }

        // Obtener datos
        List<Map<String, Object>> datos = reportesDAO.obtenerDatosTabla(tipoReporte);

        // Configurar respuesta
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=reporte_" + tipoReporte + ".pdf");

        // Generar PDF
        ReporteExporterPDF exporter = new ReporteExporterPDF();
        exporter.exportarTablaGenerica(datos, response.getOutputStream());

        // Guardar registro del reporte
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        Reporte reporte = new Reporte();
        reporte.setTipo(tipoReporte);
        reporte.setNombre("Reporte de " + tipoReporte);
        reporte.setFechaGeneracion(new Date());
        reporte.setIdUsuario(usuario.getId());

        Map<String, Object> parametros = new HashMap<>();
        parametros.put("concreteras", concreteras);
        parametros.put("responsables", responsables);
        parametros.put("materiales", materiales);
        parametros.put("fechaInicio", fechaInicio);
        parametros.put("fechaFin", fechaFin);
        parametros.put("numeroFactura", numeroFactura);
        parametros.put("numeroVenta", numeroVenta);

        reporte.setParametros(new Gson().toJson(parametros));
        reportesDAO.guardarReporte(reporte);
    }

    /**
     * GESTIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN ADMINISTRATIVA DE INVENTARIOS Control completo de inventarios
     * desde administraciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n
     */
    @GetMapping("/admin/inventarios")
    public String mostrarInventarios(Model model, HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "ADMIN,CONTADURIA,COMPRADOR")) {
            return "redirect:/";
        }

        List<Inventario> listaInventarios = inventarioDAO.listar();
        model.addAttribute("listaInventarios", listaInventarios);
        model.addAttribute("inventarioForm", new Inventario());
        return "redirect:/app?m=admin_inventarios";
    }

    @PostMapping("/admin/inventarios/guardar")
    public String guardarInventario(@ModelAttribute("inventarioForm") Inventario inventario,
            HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "ADMIN,COMPRADOR")) {
            return "redirect:/";
        }

        if (inventario.getId() == 0) {
            inventarioDAO.insertar(inventario);
        } else {
            inventarioDAO.actualizar(inventario);
        }
        return "redirect:/admin/inventarios";
    }

    @GetMapping("/admin/inventarios/editar")
    public String editarInventario(@RequestParam("id") int id,
            Model model,
            HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "ADMIN,COMPRADOR")) {
            return "redirect:/";
        }

        Inventario inventario = inventarioDAO.obtenerPorId(id);
        model.addAttribute("listaInventarios", inventarioDAO.listar());
        model.addAttribute("inventarioForm", inventario);
        return "redirect:/app?m=admin_inventarios";
    }

    @GetMapping("/admin/inventarios/eliminar")
    public String eliminarInventario(
            @RequestParam("id") int id,
            @RequestParam(value = "cantidad", required = false) Integer cantidadARestar,
            HttpSession session) throws SQLException {

        if (!validarSesionYRol(session, "ADMIN")) {
            return "redirect:/";
        }

        if (cantidadARestar == null) {
            // Borrado directo (si solo habÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â­a 1 o si el usuario decidiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³ borrar todo)
            inventarioDAO.eliminar(id);
        } else {
            // ReducciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n parcial
            inventarioDAO.reducirCantidad(id, cantidadARestar);
        }

        return "redirect:/admin/inventarios";
    }

    /**
     * GESTIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN ADMINISTRATIVA DE NOTAS DE VENTA Control administrativo de todas
     * las notas de venta
     */
    /**
     * GESTIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN ADMINISTRATIVA DE NOTAS DE VENTA Monitor central de folios y
     * estatus comerciales
     */
    @GetMapping("/admin/notaVenta")
    public String listarNotasVenta(Model model, HttpSession session) {
        // 1. Validar sesiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n y privilegios de administrador
        if (!validarSesionYRol(session, "ADMIN")) {
            return "redirect:/";
        }

        try {
            // 2. Obtener la lista de notas desde el DAO
            List<NotaVenta> lista = notaVentaDAO.listar();

            // 3. LOG DE DEPURACIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN (Revisa tu consola de salida al cargar la pÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡gina)
            System.out.println("=== DEBUG SASVK ===");
            if (lista != null) {
                System.out.println("Notas de venta encontradas: " + lista.size());
            } else {
                System.out.println("La lista de notas regresÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³ NULL");
            }
            System.out.println("====================");

            // 4. Enviar datos a la vista
            model.addAttribute("listaNotasVenta", lista);

            // 5. Objeto vacÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â­o para el formulario (si se requiere para el binding de Spring)
            model.addAttribute("notaVentaForm", new NotaVenta());

        } catch (Exception e) {
            // Captura errores de SQL o de mapeo para que no caiga el servidor
            System.err.println("ERROR CRÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚ÂTICO en /admin/notaVenta: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Error al cargar las notas de venta.");
        }

        return "redirect:/app?m=admin_notaventa";
    }

    @PostMapping("/admin/notaVenta/guardar")
    public String guardarNotaVenta(
            @RequestParam(value = "id", defaultValue = "0") int id,
            @RequestParam(value = "id_for", required = false) Integer idFor, // CAMBIO AQUÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â
            @RequestParam("cliente") int clienteId,
            @RequestParam("tipoPago") String tipoPago,
            @RequestParam(value = "diasCredito", required = false) Integer diasCredito,
            @RequestParam("total") double total,
            @RequestParam("estatus") String estatus,
            @RequestParam("estadoVenta") String estadoVenta,
            @RequestParam(value = "autorizadaPorVendedor", defaultValue = "0") int autVendedor,
            @RequestParam(value = "aceptadaPorGerente", defaultValue = "0") int acpGerente,
            @RequestParam(value = "porcentajePagado", defaultValue = "0.0") double porcPagado,
            @RequestParam(value = "diasRestantes", required = false) Integer diasRestantes,
            @RequestParam(value = "plantaId", defaultValue = "1") int plantaId,
            HttpSession session) throws SQLException {

        if (!validarSesionYRol(session, "ADMIN")) {
            return "redirect:/";
        }

        NotaVenta nv = new NotaVenta();
        nv.setId(id);
        nv.setIdFor(idFor); // Ahora aceptarÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡ null si el campo estÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡ vacÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â­o
        nv.setCliente(clienteId);
        nv.setFecha(new java.util.Date());
        nv.setTipoPago(tipoPago);
        nv.setDiasCredito(diasCredito);
        nv.setTotal(total);
        nv.setEstatus(estatus);
        nv.setEstadoVenta(estadoVenta);
        nv.setAutorizadaPorVendedor(autVendedor == 1);
        nv.setAceptadaPorGerente(acpGerente == 1);
        nv.setPorcentajePagado(porcPagado);
        nv.setDiasRestantes(diasRestantes);
        nv.setPlantaId(plantaId);

        if (id == 0) {
            notaVentaDAO.insertarCompleto(nv);
        } else {
            notaVentaDAO.actualizarCompleto(nv);
        }

        return "redirect:/admin/notaVenta";
    }

    @GetMapping("/admin/notaVenta/editar")
    public String editarNotaVenta(@RequestParam("id") int id,
            Model model,
            HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "ADMIN")) {
            return "redirect:/";
        }

        NotaVenta notaVenta = notaVentaDAO.obtenerPorId(id);
        model.addAttribute("listaNotasVenta", notaVentaDAO.listar());
        model.addAttribute("notaVentaForm", notaVenta);
        return "redirect:/app?m=admin_notaventa";
    }

    @GetMapping("/admin/notaVenta/eliminar")
    public String eliminarNotaVenta(@RequestParam("id") int id,
            HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "ADMIN")) {
            return "redirect:/";
        }

        notaVentaDAO.eliminar(id);
        return "redirect:/admin/notaVenta";
    }

    // ==================== MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œDULO DE VENTAS ====================
    /**
     * CONTROLADORES DE VENTAS Funciones: - GestiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n de clientes y cotizaciones -
     * CreaciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n y seguimiento de notas de venta - Procesamiento de pagos -
     * Consulta de ventas finalizadas - GeneraciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n de facturas - VisualizaciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n
     * de concreteras disponibles
     */
    /**
     * Dashboard principal del mÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³dulo de ventas Muestra mÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©tricas de ventas y
     * accesos rÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡pidos
     */
    @GetMapping("/admin/mantenimiento")
    public String mostrarMantenimientoAdmin(HttpSession session) {
        if (!validarSesionYRol(session, "ADMIN")) {
            return "redirect:/";
        }
        return "redirect:/app?m=admin_mantenimiento";
    }

    @GetMapping("/admin/produccion")
    public String mostrarProduccionAdmin(HttpSession session) {
        if (!validarSesionYRol(session, "ADMIN")) {
            return "redirect:/";
        }
        return "redirect:/app?m=admin_produccion";
    }

    @GetMapping("/api/admin/dashboard")
    @ResponseBody
    public ResponseEntity<?> apiAdminDashboard(HttpSession session) {
        if (!validarSesionYRol(session, "ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("pedidos", pedidoDAO.obtenerTodos().size());
            out.put("clientes", clienteDAO.obtenerTodos().size());
            out.put("usuarios", usersDAO.obtenerTodos().size());
            out.put("concreteras", concreterasDAO.listarConcreteras().size());
            out.put("inventarios", inventarioDAO.listar().size());
            out.put("notas", notaVentaDAO.listar().size());
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/admin/pedidos")
    @ResponseBody
    public ResponseEntity<?> apiAdminPedidos(HttpSession session) {
        if (!validarSesionYRol(session, "ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("pedidos", pedidoDAO.obtenerTodos());
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/admin/clientes")
    @ResponseBody
    public ResponseEntity<?> apiAdminClientes(HttpSession session) {
        if (!validarSesionYRol(session, "ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        Map<String, Object> out = new HashMap<>();
        out.put("success", true);
        out.put("clientes", clienteDAO.obtenerTodos());
        return ResponseEntity.ok(out);
    }

    @GetMapping("/api/admin/usuarios")
    @ResponseBody
    public ResponseEntity<?> apiAdminUsuarios(HttpSession session) {
        if (!validarSesionYRol(session, "ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        Map<String, Object> out = new HashMap<>();
        out.put("success", true);
        out.put("usuarios", usersDAO.obtenerTodos());
        return ResponseEntity.ok(out);
    }

    @GetMapping("/api/admin/concreteras")
    @ResponseBody
    public ResponseEntity<?> apiAdminConcreteras(HttpSession session) {
        if (!validarSesionYRol(session, "ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("concreteras", construirResumenConcreteras(null));
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/admin/reportes")
    @ResponseBody
    public ResponseEntity<?> apiAdminReportes(HttpSession session) {
        if (!validarSesionYRol(session, "ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("tablas", reportesDAO.obtenerTablas());
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/admin/mantenimientos")
    @ResponseBody
    public ResponseEntity<?> apiAdminMantenimientos(HttpSession session) {
        if (!validarSesionYRol(session, "ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("mantenimientos", mantenimientoOperativoDAO.listarBitacora(null, null));
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/admin/inventarios")
    @ResponseBody
    public ResponseEntity<?> apiAdminInventarios(HttpSession session) {
        if (!validarSesionYRol(session, "ADMIN,CONTADURIA,COMPRADOR")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("inventarios", inventarioDAO.listar());
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/admin/notas")
    @ResponseBody
    public ResponseEntity<?> apiAdminNotas(HttpSession session) {
        if (!validarSesionYRol(session, "ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("notas", notaVentaDAO.listar());
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/admin/produccion")
    @ResponseBody
    public ResponseEntity<?> apiAdminProduccion(HttpSession session) {
        if (!validarSesionYRol(session, "ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("produccion", produccionDAO.listar());
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/venta/dashboard")
    public String mostrarDashboardVenta(HttpSession session, Model model) {
        if (!validarSesionYRol(session, "VENTA")) {
            return "redirect:/";
        }
        return "redirect:/app?m=venta_dashboard";
    }

    /**
     * GESTIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN DE CLIENTES EN VENTAS - CRUD completo para AuthController
     */
    @GetMapping("/venta/clientes")
    public String ventaClientes(HttpSession session, Model model) {
        if (!validarSesionYRol(session, "VENTA")) {
            return "redirect:/";
        }
        return "redirect:/app?m=venta_clientes";
    }

    @PostMapping("/venta/clientes/guardar")
    public String guardarCliente(
            @RequestParam(name = "id", required = false) Integer id, // Spring detecta si es nulo o viene con valor
            @RequestParam("nombre") String nombre,
            @RequestParam("telefono") String telefono,
            @RequestParam("correo") String correo,
            @RequestParam(name = "direccion", required = false) String direccion,
            HttpSession session) {

        if (!validarSesionYRol(session, "VENTA")) {
            return "redirect:/";
        }

        try {
            Cliente cliente = new Cliente();
            cliente.setNombre(nombre);
            cliente.setTelefono(telefono);
            cliente.setCorreo(correo);
            cliente.setDireccion(direccion);

            if (id == null || id == 0) {
                // INSERTAR
                clienteDAO.insertarCliente(cliente);
            } else {
                // ACTUALIZAR
                cliente.setId(id);
                clienteDAO.actualizarCliente(cliente);
            }
            return "redirect:/venta/clientes?success=true";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/venta/clientes?error=true";
        }
    }

    @GetMapping("/venta/clientes/obtener")
    @ResponseBody
    public Cliente obtenerCliente(@RequestParam("id") int id, HttpSession session) {
        if (!validarSesionYRol(session, "VENTA")) {
            return null;
        }
        return clienteDAO.obtenerPorId(id); // AsegÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Âºrate de tener este mÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©todo en tu DAO
    }

    @GetMapping("/venta/clientes/editar")
    public String editarCliente(@RequestParam("id") int id, HttpSession session, Model model) {
        if (!validarSesionYRol(session, "VENTA")) {
            return "redirect:/";
        }

        Cliente clienteEditar = clienteDAO.obtenerTodos().stream()
                .filter(c -> c.getId() == id)
                .findFirst()
                .orElse(null);

        model.addAttribute("clienteEditar", clienteEditar);
        model.addAttribute("listaClientes", clienteDAO.obtenerTodos());
        return "redirect:/app?m=venta_clientes";
    }

    @GetMapping("/venta/clientes/eliminar")
    public String eliminarCliente(@RequestParam("id") int id, HttpSession session) {
        if (!validarSesionYRol(session, "VENTA")) {
            return "redirect:/";
        }

        try {
            boolean exito = clienteDAO.eliminarCliente(id);
            if (exito) {
                return "redirect:/venta/clientes?success=true";
            } else {
                return "redirect:/venta/clientes?error=true";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/venta/clientes?error=true";
        }
    }

    /**
     * VISUALIZACIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN DE CONCRETERAS EN VENTAS Permite al ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡rea de ventas
     * consultar las concreteras disponibles
     */
    @GetMapping("/venta/concreteras")
    public String mostrarConcreterasVenta(Model model, HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "VENTA")) {
            return "redirect:/";
        }

        List<Concreteras> lista = concreterasDAO.listarConcreteras();
        int plantaId = obtenerPlantaSesion(session);
        if (plantaId > 0) {
            lista.removeIf(c -> c.getId() != plantaId);
        }
        model.addAttribute("listaConcreteras", lista);
        model.addAttribute("concreteraForm", new Concreteras());
        return "redirect:/app?m=venta_dashboard";
    }

    /**
     * GESTIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN DE NOTAS DE VENTA CRUD completo de notas de venta y cotizaciones
     */
    @GetMapping("/venta/notaVenta")
    public String listarNotasVentaVenta(Model model, HttpSession session) {
        if (!validarSesionYRol(session, "VENTA")) {
            return "redirect:/";
        }

        int plantaIdSesion = obtenerPlantaSesion(session);
        List<NotaVenta> listaNotasVenta = filtrarNotasPorPlanta(notaVentaDAO.listar(), plantaIdSesion);
        List<Cliente> listaClientes = clienteDAO.obtenerTodos();
        List<Inventario> inventario = plantaIdSesion > 0
                ? inventarioDAO.listarPorPlanta(plantaIdSesion)
                : inventarioDAO.listar();

        // Crear instancia y obtener todas las fÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³rmulas
        FormulasDAO formulasDAO = new FormulasDAO();
        List<Formula> formulas = formulasDAO.listarPorPlanta(plantaIdSesion);

        model.addAttribute("listaNotasVenta", listaNotasVenta);
        model.addAttribute("listaClientes", listaClientes);
        model.addAttribute("inventario", inventario);
        model.addAttribute("formulas", formulas);
        model.addAttribute("notaVentaForm", new NotaVenta());

        return "redirect:/app?m=venta_notaventa";
    }

    @PostMapping("/venta/notaVenta/guardar")
    public String guardarCotizacion(
            @RequestParam(value = "id", required = false) Integer id,
            @RequestParam("cliente") int clienteId,
            @RequestParam("fecha") String fechaStr,
            @RequestParam("total") double total,
            @RequestParam(value = "formulaId", required = false) Integer formulaId,
            @RequestParam("tipoPago") String tipoPago,
            @RequestParam(value = "diasCredito", required = false) Integer diasCredito,
            @RequestParam(value = "porcentajePagado", required = false) Double porcentajePagado,
            @RequestParam(value = "diasRestantes", required = false) Integer diasRestantes,
            HttpServletRequest request,
            HttpSession session) {

        if (!validarSesionYRol(session, "VENTA")) {
            return "redirect:/";
        }

        try {
            NotaVenta notaVenta = new NotaVenta();
            if (id != null && id > 0) {
                notaVenta.setId(id);
            }
            notaVenta.setCliente(clienteId);
            notaVenta.setFecha(new SimpleDateFormat("yyyy-MM-dd").parse(fechaStr));
            notaVenta.setTotal(total);
            notaVenta.setTipoPago(tipoPago);
            notaVenta.setEstadoVenta("Pendiente para venta");
            notaVenta.setPlantaId(obtenerPlantaSesion(session));
            notaVenta.setFormulaId(formulaId);

            String tipoPagoNormalizado = java.text.Normalizer.normalize(tipoPago == null ? "" : tipoPago.trim(), java.text.Normalizer.Form.NFD)
                    .replaceAll("\\p{M}", "");
            if ("credito".equalsIgnoreCase(tipoPagoNormalizado)) {
                notaVenta.setDiasCredito(diasCredito != null ? diasCredito : 0);
                notaVenta.setPorcentajePagado(porcentajePagado != null ? porcentajePagado : 0.0);
                notaVenta.setDiasRestantes(diasRestantes != null ? diasRestantes : 0);
            } else {
                notaVenta.setDiasCredito(0);
                notaVenta.setPorcentajePagado(0.0);
                notaVenta.setDiasRestantes(0);
            }

            // INSERTA nota y obtiene ID generado (nota: ver mÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡s abajo la modificaciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n de NotaVentaDAO.insertar)
            int notaId = notaVentaDAO.insertar(notaVenta); // ahora devuelve int (id) o <=0 si fallÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³

            if (notaId <= 0) {
                return "redirect:/venta/notaVenta?error=guardar";
            }

            cronogramaProduccionDAO.asegurarRegistroVenta(notaId, notaVenta.getPlantaId());

            // Procesar productos y cantidades enviados desde el form
            String[] productos = request.getParameterValues("productoId");
            String[] cantidades = request.getParameterValues("cantidad");

            if (productos != null && cantidades != null) {
                int len = Math.min(productos.length, cantidades.length);
                for (int i = 0; i < len; i++) {
                    try {
                        int productoId = Integer.parseInt(productos[i]);
                        int cantidad = Integer.parseInt(cantidades[i]);
                        if (cantidad <= 0) {
                            continue; // ignorar cantidades cero
                        }
                        // obtener precio actual desde inventario (si quieres fijar precio del detalle)
                        Inventario inv = inventarioDAO.obtenerPorId(productoId);
                        double precioUnitario = (inv != null) ? inv.getPrecio() : 0.0;

                        // Insertar detalle
                        boolean okDet = notaVentaDAO.insertarDetalle(notaId, productoId, cantidad, precioUnitario);

                        // Reducir stock (usa el mÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©todo existente de tu InventarioDAO)
                        boolean okStock = false;
                        try {
                            okStock = inventarioDAO.reducirStock(productoId, cantidad);
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }

                        if (!okDet) {
                            System.err.println("Fallo al insertar detalle para nota " + notaId + " producto " + productoId);
                        }
                        if (!okStock) {
                            System.err.println("Fallo al reducir stock para producto " + productoId + " cantidad " + cantidad);
                            // AquÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â­ podrÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â­as decidir revertir (no implementado) o marcar alerta.
                        }

                    } catch (NumberFormatException nfe) {
                        // skip y log
                        nfe.printStackTrace();
                    }
                }
            }

            return "redirect:/venta/notaVenta?success=true";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/venta/notaVenta?error=general";
        }
    }

    @GetMapping("/venta/inventario/listar")
    @ResponseBody
    public List<Inventario> listarInventarioJson(HttpSession session) {
        try {
            int plantaId = obtenerPlantaSesion(session);
            if (plantaId > 0) {
                return inventarioDAO.listarPorPlanta(plantaId);
            }
            return inventarioDAO.obtenerInventarioDisponible();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    @GetMapping("/venta/notaVenta/editar")
    public String editarNotaVentaVenta(@RequestParam("id") int id, Model model, HttpSession session) {
        if (!validarSesionYRol(session, "VENTA")) {
            return "redirect:/";
        }

        NotaVenta notaVenta = notaVentaDAO.obtenerPorId(id);
        int plantaSesion = obtenerPlantaSesion(session);
        if (plantaSesion > 0 && notaVenta != null && notaVenta.getPlantaId() != plantaSesion) {
            return "redirect:/app?m=venta_notaventa";
        }
        model.addAttribute("notaVentaForm", notaVenta);
        model.addAttribute("listaNotasVenta", filtrarNotasPorPlanta(notaVentaDAO.listar(), plantaSesion));
        model.addAttribute("listaClientes", clienteDAO.obtenerTodos());
        model.addAttribute("editarMode", true);

        return "redirect:/app?m=venta_notaventa";
    }

    @GetMapping("/venta/notaVenta/eliminar")
    public String eliminarNotaVentaVenta(@RequestParam("id") int id, HttpSession session) {
        if (!validarSesionYRol(session, "VENTA")) {
            return "redirect:/";
        }

        NotaVenta nota = notaVentaDAO.obtenerPorId(id);
        int plantaSesion = obtenerPlantaSesion(session);
        if (plantaSesion <= 0 || (nota != null && nota.getPlantaId() == plantaSesion)) {
            notaVentaDAO.eliminar(id);
        }
        return "redirect:/app?m=venta_notaventa";
    }

    @GetMapping("/venta/notaVenta/obtener")
    @ResponseBody
    public ResponseEntity<NotaVenta> obtenerNotaVentaPorId(@RequestParam("id") int id, HttpSession session) {
        if (!validarSesionYRol(session, "VENTA")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        NotaVentaDAO notaVentaDAO = new NotaVentaDAO();
        NotaVenta notaVenta = notaVentaDAO.obtenerPorId(id);

        if (notaVenta != null) {
            return ResponseEntity.ok(notaVenta);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    /**
     * GESTIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN DE PAGOS Procesamiento y seguimiento de pagos de ventas
     */
    @GetMapping("/venta/pagos")
    public String verPagos(Model model, HttpSession session) {
        if (!validarSesionYRol(session, "VENTA")) {
            return "redirect:/";
        }

        NotaVentaDAO notaVentaDAO = new NotaVentaDAO();
        int plantaSesion = obtenerPlantaSesion(session);
        List<NotaVenta> listaNotasVenta = filtrarNotasPorPlanta(notaVentaDAO.obtenerNotasConSaldoPendiente(), plantaSesion);

        model.addAttribute("listaNotasVenta", listaNotasVenta);
        model.addAttribute("totalNotas", listaNotasVenta.size());

        return "redirect:/app?m=venta_pagos";
    }

    @PostMapping("/venta/pagos/registrar")
    @ResponseBody
    public ResponseEntity<?> registrarPago(
            @RequestParam("notaVentaId") int notaVentaId,
            @RequestParam("monto") double monto,
            @RequestParam("metodoPago") String metodoPago,
            @RequestParam(value = "referencia", required = false) String referencia,
            @RequestParam(value = "notas", required = false) String notas,
            HttpSession session) {

        try {
            if (!validarSesionYRol(session, "VENTA")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Collections.singletonMap("message", "SesiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n invÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡lida"));
            }

            // Validaciones de entrada
            if (monto <= 0) {
                return ResponseEntity.badRequest()
                        .body(Collections.singletonMap("message", "El monto debe ser mayor a 0"));
            }

            if (metodoPago == null || metodoPago.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Collections.singletonMap("message", "El mÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©todo de pago es requerido"));
            }

            if (notaVentaId <= 0) {
                return ResponseEntity.badRequest()
                        .body(Collections.singletonMap("message", "ID de nota de venta invÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡lido"));
            }

            // Verificar existencia de nota de venta y calcular saldo
            NotaVentaDAO notaVentaDAO = new NotaVentaDAO();
            NotaVenta notaVenta = notaVentaDAO.obtenerPorId(notaVentaId);
            if (notaVenta == null) {
                return ResponseEntity.badRequest()
                        .body(Collections.singletonMap("message", "La nota de venta no existe"));
            }
            int plantaSesion = obtenerPlantaSesion(session);
            if (plantaSesion > 0 && notaVenta.getPlantaId() != plantaSesion) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Collections.singletonMap("message", "La nota no pertenece a tu concretera"));
            }

            PagoDAO pagoDAO = new PagoDAO();
            List<Pago> pagosExistentes = pagoDAO.obtenerPagosPorNotaVenta(notaVentaId);
            double totalPagado = pagosExistentes.stream().mapToDouble(Pago::getMonto).sum();
            double saldoPendiente = notaVenta.getTotal() - totalPagado;

            // Validar que el monto no exceda el saldo pendiente
            if (monto > saldoPendiente) {
                return ResponseEntity.badRequest()
                        .body(Collections.singletonMap("message",
                                String.format("El monto ($%.2f) no puede ser mayor al saldo pendiente ($%.2f)",
                                        monto, saldoPendiente)));
            }

            // Crear y registrar el pago
            Pago pago = new Pago();
            pago.setNotaVentaId(notaVentaId);
            pago.setMonto(monto);
            pago.setMetodoPago(metodoPago.trim());
            pago.setReferencia(referencia != null && !referencia.trim().isEmpty() ? referencia.trim() : null);
            pago.setNotas(notas != null && !notas.trim().isEmpty() ? notas.trim() : null);

            boolean exito = pagoDAO.registrarPago(pago);

            if (exito) {
                double nuevoSaldo = saldoPendiente - monto;
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Pago registrado exitosamente");
                response.put("nuevoSaldo", nuevoSaldo);
                response.put("pagoId", pago.getId());

                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(Collections.singletonMap("message", "Error al registrar el pago en la base de datos"));
            }

        } catch (Exception e) {
            System.err.println("Error en registrar pago: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.singletonMap("message", "Error interno del servidor: " + e.getMessage()));
        }
    }

    /**
     * VISUALIZACIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN DE VENTAS FINALIZADAS Consulta de ventas completadas y
     * pagadas
     */
    @GetMapping("/venta/ventas")
    public String verVentasFinalizadas(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Model model, HttpSession session) {

        if (!validarSesionYRol(session, "VENTA,ADMIN")) {
            return "redirect:/";
        }

        try {
            String estadoTarget = "Venta finalizada y pagada";

            // 1. Obtener ventas paginadas
            int totalVentas = notaVentaDAO.contarPorEstado(estadoTarget);
            int totalPages = (int) Math.ceil((double) totalVentas / size);
            List<NotaVenta> ventasFinalizadas = notaVentaDAO.listarPorEstadoPaginado(estadoTarget, page, size);
            int plantaSesion = obtenerPlantaSesion(session);
            ventasFinalizadas = filtrarNotasPorPlanta(ventasFinalizadas, plantaSesion);
            if (plantaSesion > 0) {
                List<NotaVenta> todasFinalizadas = filtrarNotasPorPlanta(
                        notaVentaDAO.listarPorEstadoPaginado(estadoTarget, 1, 100000),
                        plantaSesion
                );
                totalVentas = todasFinalizadas != null ? todasFinalizadas.size() : 0;
                totalPages = Math.max(1, (int) Math.ceil((double) totalVentas / size));
            }

            // 2. CARGAR TODOS LOS CLIENTES (Esto es lo que faltaba)
            // Usamos el mÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©todo que ya corregimos anteriormente que trae ID y Nombre
            List<Cliente> listaClientes = clienteDAO.obtenerTodos();

            // 3. Pasar ambas listas al modelo
            model.addAttribute("listaVentas", ventasFinalizadas);
            model.addAttribute("listaClientes", listaClientes); // <--- IMPORTANTE

            model.addAttribute("paginaActual", page);
            model.addAttribute("totalPaginas", totalPages);

            System.out.println("DEBUG: Clientes enviados al historial: " + (listaClientes != null ? listaClientes.size() : 0));

        } catch (Exception e) {
            e.printStackTrace();
        }

        return "redirect:/app?m=venta_ventas";
    }

    @PostMapping("/venta/guardarNueva")
    public String guardarNuevaVenta(
            @RequestParam("clienteId") int clienteId,
            @RequestParam("total") double total,
            @RequestParam("tipoPago") String tipoPago,
            @RequestParam(value = "diasCredito", required = false) Integer diasCredito,
            @RequestParam(value = "formulaId", required = false) Integer formulaId,
            HttpSession session) throws SQLException {

        if (!validarSesionYRol(session, "VENTA,ADMIN")) {
            return "redirect:/";
        }

        NotaVenta nv = new NotaVenta();
        nv.setCliente(clienteId);
        nv.setFecha(new java.util.Date());
        nv.setTotal(total);
        nv.setTipoPago(tipoPago);
        nv.setDiasCredito(diasCredito != null ? diasCredito : 0);
        nv.setFormulaId(formulaId);

        // Por defecto, al ser nueva desde el ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡rea de ventas, 
        // la marcamos como pendiente o finalizada segÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Âºn el pago
        if ("Contado".equalsIgnoreCase(tipoPago)) {
            nv.setEstadoVenta("Venta finalizada y pagada");
            nv.setEstatus("Suministrada");
        } else {
            nv.setEstadoVenta("Pendiente para venta");
            nv.setEstatus("Autorizada");
        }
        nv.setPlantaId(obtenerPlantaSesion(session));

        // Usamos el mÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©todo insertarCompleto que ya creamos en el DAO
        boolean exito = notaVentaDAO.insertarCompleto(nv);

        if (exito) {
            return "redirect:/venta/ventas?success=true";
        } else {
            return "redirect:/venta/ventas?error=true";
        }
    }

    /**
     * SISTEMA DE FACTURACIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN GeneraciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n y gestiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n de facturas
     */
    @GetMapping("/venta/facturar")
    public String mostrarVentasFacturables(
            @RequestParam(name = "estado", required = false) String estado,
            @RequestParam(name = "fechaInicio", required = false) String fechaInicio,
            @RequestParam(name = "fechaFin", required = false) String fechaFin,
            @RequestParam(name = "pagina", defaultValue = "1") int pagina,
            Model model,
            HttpSession session) {

        if (!validarSesionYRol(session, "VENTA")) {
            return "redirect:/";
        }

        List<NotaVenta> ventas = notaVentaDAO.listarParaFacturar(estado, fechaInicio, fechaFin, pagina);
        ventas = filtrarNotasPorPlanta(ventas, obtenerPlantaSesion(session));
        model.addAttribute("listaVentas", ventas);
        model.addAttribute("paginaActual", pagina);

        return "redirect:/app?m=venta_facturar";
    }

    @PostMapping("/venta/procesar-facturas")
    public String procesarFacturas(
            @RequestParam("idsVentas") List<Integer> idsVentas,
            @RequestParam("metodoPago") String metodoPago,
            @RequestParam("formaPago") String formaPago,
            @RequestParam("usoCFDI") String usoCFDI,
            HttpSession session) {

        if (!validarSesionYRol(session, "VENTA")) {
            return "redirect:/";
        }

        facturaService.generarFacturas(idsVentas, metodoPago, formaPago, usoCFDI);
        return "redirect:/venta/facturar?success=true";
    }

    @PostMapping("/facturacion/generar")
    public String generarFacturacionGeneral(
            @RequestParam("idsVentas") List<Integer> idsVentas,
            @RequestParam("metodoPago") String metodoPago,
            @RequestParam("formaPago") String formaPago,
            @RequestParam("usoCFDI") String usoCFDI,
            HttpSession session) {

        if (!validarSesionYRol(session, "VENTA,CONTADURIA,ADMIN,ADMINISTRACION")) {
            return "redirect:/";
        }

        try {
            int plantaSesion = obtenerPlantaSesion(session);
            List<Integer> idsPermitidos = new ArrayList<>();
            if (idsVentas != null) {
                for (Integer idVenta : idsVentas) {
                    NotaVenta nv = notaVentaDAO.obtenerPorId(idVenta);
                    if (nv != null && (plantaSesion <= 0 || nv.getPlantaId() == plantaSesion)) {
                        idsPermitidos.add(idVenta);
                    }
                }
            }

            facturaService.generarFacturas(idsPermitidos, metodoPago, formaPago, usoCFDI);
            String rol = ((Usuario) session.getAttribute("usuario")).getRol();
            if ("VENTA".equalsIgnoreCase(rol)) {
                return "redirect:/venta/facturar?success=true";
            }
            return "redirect:/contaduria/facturar?success=true";
        } catch (Exception ex) {
            ex.printStackTrace();
            String rol = ((Usuario) session.getAttribute("usuario")).getRol();
            if ("VENTA".equalsIgnoreCase(rol)) {
                return "redirect:/venta/facturar?error=true";
            }
            return "redirect:/contaduria/facturar?error=true";
        }
    }

    @GetMapping("/venta/previsualizar-factura/{id}")
    public String previsualizarFactura(
            @PathVariable int id,
            Model model,
            HttpSession session) {

        if (!validarSesionYRol(session, "VENTA")) {
            return "redirect:/";
        }

        NotaVenta venta = notaVentaDAO.obtenerPorId(id);
        model.addAttribute("venta", venta);

        return "redirect:/app?m=venta_facturar";
    }

    // ==================== MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œDULO DE COMPRAS ====================
    /**
     * CONTROLADORES DE COMPRAS Funciones: - GestiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n de ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³rdenes de compra -
     * RecepciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n de mercancÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â­as - Control de inventarios - Consumo de materiales
     * - Seguimiento de proveedores
     */
    /**
     * GESTIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN DE ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œRDENES DE COMPRA CRUD completo de ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³rdenes de compra a
     * proveedores
     */
    private String normalizarTextoVenta(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase(Locale.ROOT);
    }

    private boolean esVentaCreditoOperativa(NotaVenta nota) {
        if (nota == null) {
            return false;
        }
        String tipoPago = normalizarTextoVenta(nota.getTipoPago());
        String estatus = normalizarTextoVenta(nota.getEstatus());
        String estado = normalizarTextoVenta(nota.getEstadoVenta());
        return "credito".equals(tipoPago)
                && !estatus.contains("cotiz")
                && !estado.contains("cancel")
                && !estado.contains("rechaz");
    }

    private boolean esVentaContadoFinalizada(NotaVenta nota) {
        if (nota == null) {
            return false;
        }
        return "venta finalizada y pagada".equals(normalizarTextoVenta(nota.getEstadoVenta()));
    }

    private boolean esCotizacionPendiente(NotaVenta nota) {
        if (nota == null) {
            return false;
        }
        if (esVentaContadoFinalizada(nota) || esVentaCreditoOperativa(nota)) {
            return false;
        }
        String estado = normalizarTextoVenta(nota.getEstadoVenta());
        String estatus = normalizarTextoVenta(nota.getEstatus());
        boolean esSimulacion = estado.contains("cotiz")
                || estatus.contains("cotiz")
                || estado.contains("pendiente para venta");
        boolean esVentaReal = estado.contains("finalizada")
                || estado.contains("suministrada")
                || estado.contains("facturada")
                || estatus.contains("suministrada")
                || estatus.contains("facturada");
        return esSimulacion && !esVentaReal;
    }

    @GetMapping("/api/venta/dashboard")
    @ResponseBody
    public ResponseEntity<?> apiVentaDashboard(HttpSession session) {
        if (!validarSesionYRol(session, "VENTA")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int planta = obtenerPlantaSesion(session);
            List<Map<String, Object>> alertas = new ArrayList<>();
            List<NotaVenta> conSaldo = filtrarNotasPorPlanta(notaVentaDAO.obtenerNotasConSaldoPendiente(), planta);
            LocalDate hoy = LocalDate.now();
            for (NotaVenta base : conSaldo) {
                NotaVenta full = notaVentaDAO.obtenerPorId(base.getId());
                if (full == null || full.getFecha() == null) continue;
                if (full.getTipoPago() == null || !"credito".equalsIgnoreCase(full.getTipoPago())) continue;
                int diasCredito = full.getDiasCredito() != null ? full.getDiasCredito() : 0;
                if (diasCredito <= 0) continue;
                LocalDate fechaBase;
                if (full.getFecha() instanceof java.sql.Date) {
                    fechaBase = ((java.sql.Date) full.getFecha()).toLocalDate();
                } else {
                    fechaBase = full.getFecha().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                }
                LocalDate vencimiento = fechaBase.plusDays(diasCredito);
                long diasRestantes = ChronoUnit.DAYS.between(hoy, vencimiento);
                Map<String, Object> a = new HashMap<>();
                a.put("notaId", full.getId());
                a.put("cliente", base.getNombreCliente());
                a.put("saldo", Math.max(0, base.getTotal() - base.getTotalPagado()));
                a.put("fechaCotizacion", fechaBase.toString());
                a.put("fechaVencimiento", vencimiento.toString());
                a.put("diasRestantes", diasRestantes);
                alertas.add(a);
            }
            alertas.sort((a, b) -> Long.compare(Long.parseLong(String.valueOf(a.get("diasRestantes"))), Long.parseLong(String.valueOf(b.get("diasRestantes")))));
            List<NotaVenta> notasPlanta = filtrarNotasPorPlanta(notaVentaDAO.listar(), planta);
            int cotizaciones = 0;
            for (NotaVenta nota : notasPlanta) {
                if (esCotizacionPendiente(nota)) {
                    cotizaciones++;
                }
            }
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("clientes", clienteDAO.obtenerTodos().size());
            out.put("cotizaciones", cotizaciones);
            out.put("pendientesPago", filtrarNotasPorPlanta(notaVentaDAO.obtenerNotasConSaldoPendiente(), planta).size());
            out.put("facturables", filtrarNotasPorPlanta(notaVentaDAO.listarParaFacturar(null, null, null, 1), planta).size());
            out.put("alertasCobro", alertas);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/venta/clientes")
    @ResponseBody
    public ResponseEntity<?> apiVentaClientes(HttpSession session) {
        if (!validarSesionYRol(session, "VENTA")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("clientes", clienteDAO.obtenerTodos());
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @PostMapping("/api/venta/clientes")
    @ResponseBody
    public ResponseEntity<?> apiGuardarClienteVenta(@RequestBody Map<String, Object> payload, HttpSession session) {
        if (!validarSesionYRol(session, "VENTA")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int idParsed = convertirDatoEntero(payload.get("id"));
            Integer id = idParsed > 0 ? idParsed : null;
            Cliente c = new Cliente();
            c.setNombre(String.valueOf(payload.getOrDefault("nombre", "")));
            c.setTelefono(String.valueOf(payload.getOrDefault("telefono", "")));
            c.setCorreo(String.valueOf(payload.getOrDefault("correo", "")));
            c.setDireccion(String.valueOf(payload.getOrDefault("direccion", "")));
            boolean ok;
            if (id == null || id <= 0) {
                ok = clienteDAO.insertarCliente(c);
            } else {
                c.setId(id);
                ok = clienteDAO.actualizarCliente(c);
            }
            return ResponseEntity.ok(Collections.singletonMap("success", ok));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @DeleteMapping("/api/venta/clientes/{id}")
    @ResponseBody
    public ResponseEntity<?> apiEliminarClienteVenta(@PathVariable("id") int id, HttpSession session) {
        if (!validarSesionYRol(session, "VENTA")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            boolean ok = clienteDAO.eliminarCliente(id);
            return ResponseEntity.ok(Collections.singletonMap("success", ok));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/venta/notas")
    @ResponseBody
    public ResponseEntity<?> apiVentaNotas(HttpSession session) {
        if (!validarSesionYRol(session, "VENTA")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int planta = obtenerPlantaSesion(session);
            List<NotaVenta> todas = filtrarNotasPorPlanta(notaVentaDAO.listar(), planta);
            List<NotaVenta> notas = new ArrayList<>();
            for (NotaVenta n : todas) {
                if (esCotizacionPendiente(n)) {
                    notas.add(n);
                }
            }
            List<Cliente> clientes = clienteDAO.obtenerTodos();
            List<Inventario> inventario = planta > 0 ? inventarioDAO.listarPorPlanta(planta) : inventarioDAO.listar();
            List<Formula> formulas = new FormulasDAO().listarPorPlanta(planta);
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("notas", notas);
            out.put("clientes", clientes);
            out.put("inventario", inventario);
            out.put("formulas", formulas);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @PostMapping("/api/venta/notas")
    @ResponseBody
    public ResponseEntity<?> apiGuardarNotaVenta(@RequestBody Map<String, Object> payload, HttpSession session) {
        if (!validarSesionYRol(session, "VENTA")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int clienteId = convertirDatoEntero(payload.get("clienteId"));
            if (clienteId <= 0) {
                clienteId = convertirDatoEntero(payload.get("cliente"));
            }
            int formulaId = convertirDatoEntero(payload.get("formulaId"));
            BigDecimal m3 = new BigDecimal(String.valueOf(payload.getOrDefault("m3", payload.getOrDefault("volumenM3", "0"))));
            if (clienteId <= 0 || formulaId <= 0 || m3.compareTo(BigDecimal.ZERO) <= 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "Cliente, formula y m3 son obligatorios"));
            }

            String ubicacion = String.valueOf(payload.getOrDefault("ubicacion", payload.getOrDefault("destino", ""))).trim();
            String fechaSuministroStr = String.valueOf(payload.getOrDefault("fechaSuministro", "")).trim();
            String fechaProgramadaStr = String.valueOf(payload.getOrDefault("fechaProgramadaSurtir", "")).trim();
            String clausulasPago = String.valueOf(payload.getOrDefault("clausulas", "")).trim();
            String clausulasSuministro = String.valueOf(payload.getOrDefault("clausulasGenerales", "")).trim();
            if (ubicacion.isEmpty() || fechaSuministroStr.isEmpty() || fechaProgramadaStr.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "Ubicacion, fecha de suministro y fecha programada son obligatorias"));
            }

            BigDecimal distanciaKm;
            try {
                distanciaKm = new BigDecimal(String.valueOf(payload.getOrDefault("distanciaKm", "30")));
            } catch (Exception ex) {
                distanciaKm = new BigDecimal("30");
            }
            String zonaComercial = String.valueOf(payload.getOrDefault("zonaComercial", "CENTRO")).trim();
            Integer viajes = convertirDatoEnteroSeguro(payload.get("viajes"));

            int plantaId = obtenerPlantaSesion(session);
            Map<String, Object> calculo = calcularPrecioFormulaVenta(
                    formulaId, m3, plantaId, distanciaKm, zonaComercial,
                    null, null, null, viajes, null, null);
            BigDecimal totalFormula = (BigDecimal) calculo.get("totalVenta");
            if (totalFormula == null || totalFormula.compareTo(BigDecimal.ZERO) <= 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "No se pudo calcular el precio de la formula"));
            }

            boolean precioEspecial = parseBooleanFlexible(payload.get("precioEspecial"));
            String ajusteEspecialModo = String.valueOf(payload.getOrDefault("ajusteEspecialModo", "sumar")).trim();
            BigDecimal ajusteEspecialSinIva = parseBigDecimalSeguro(payload.get("ajusteEspecialSinIva"), "0");

            BigDecimal precioSinIvaM3 = parseBigDecimalNullable(calculo.get("precioSinIvaM3"));
            if (precioSinIvaM3 == null || precioSinIvaM3.compareTo(BigDecimal.ZERO) < 0) {
                precioSinIvaM3 = parseBigDecimalNullable(calculo.get("precioComercialSinIvaM3"));
            }
            BigDecimal totalSinIvaBase = precioSinIvaM3 != null
                    ? precioSinIvaM3.multiply(m3)
                    : totalFormula.divide(IVA_FACTOR_GENERAL, 6, RoundingMode.HALF_UP);
            BigDecimal totalSinIvaAjustado = aplicarAjusteEspecialSinIva(
                    totalSinIvaBase,
                    precioEspecial,
                    ajusteEspecialModo,
                    ajusteEspecialSinIva);
            totalFormula = totalSinIvaAjustado.multiply(IVA_FACTOR_GENERAL).setScale(6, RoundingMode.HALF_UP);

            java.sql.Date fechaSuministro;
            try {
                fechaSuministro = java.sql.Date.valueOf(fechaSuministroStr);
            } catch (Exception ex) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "Fecha de suministro invalida (yyyy-MM-dd)"));
            }
            java.sql.Timestamp fechaProgramada = parseFechaProgramada(fechaProgramadaStr);
            if (fechaProgramada == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "Fecha programada invalida (yyyy-MM-ddTHH:mm)"));
            }

            NotaVenta notaVenta = new NotaVenta();
            notaVenta.setCliente(clienteId);
            notaVenta.setFecha(new java.util.Date());
            notaVenta.setTotal(totalFormula.doubleValue());
            notaVenta.setTipoPago("Contado");
            notaVenta.setDiasCredito(0);
            notaVenta.setFormulaId(formulaId);
            notaVenta.setEstadoVenta("Pendiente para venta");
            notaVenta.setEstatus("CotizaciÃƒÂ³n");
            notaVenta.setPlantaId(plantaId);
            notaVenta.setOrigenCotizacion("formula");
            notaVenta.setVolumenM3(m3.doubleValue());
            notaVenta.setUbicacionSuministro(ubicacion);
            notaVenta.setFechaSuministro(fechaSuministro);
            notaVenta.setFechaProgramadaSurtir(fechaProgramada);
            notaVenta.setClausulasPago(clausulasPago);
            notaVenta.setClausulasSuministro(clausulasSuministro);

            int notaId = notaVentaDAO.insertarVentaFormula(notaVenta);
            if (notaId <= 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "No se pudo guardar la cotizacion"));
            }

            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("id", notaId);
            out.put("total", totalFormula);
            out.put("totalSinIvaAjustado", totalSinIvaAjustado.setScale(2, RoundingMode.HALF_UP));
            out.put("precioEspecial", precioEspecial);
            out.put("ajusteEspecialModo", ajusteEspecialModo);
            out.put("ajusteEspecialSinIva", ajusteEspecialSinIva.setScale(2, RoundingMode.HALF_UP));
            out.put("calculo", calculo);
            out.put("simulacion", true);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @PostMapping("/api/venta/notas/{id}/convertir")
    @ResponseBody
    public ResponseEntity<?> apiConvertirCotizacionVenta(@PathVariable("id") int id,
                                                         @RequestBody Map<String, Object> payload,
                                                         HttpSession session) {
        if (!validarSesionYRol(session, "VENTA,ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            NotaVenta nota = notaVentaDAO.obtenerPorId(id);
            if (nota == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Collections.singletonMap("message", "Cotizacion no encontrada"));
            }
            int plantaSesion = obtenerPlantaSesion(session);
            if (plantaSesion > 0 && nota.getPlantaId() != plantaSesion) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Collections.singletonMap("message", "La cotizacion no pertenece a tu concretera"));
            }
            if (!esCotizacionPendiente(nota)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "La cotizacion ya fue convertida o no se puede convertir"));
            }

            String tipoPagoSolicitado = String.valueOf(payload.getOrDefault("tipoPago", "Contado"));
            boolean esCredito = "credito".equalsIgnoreCase(tipoPagoSolicitado != null ? tipoPagoSolicitado.trim() : "");
            int diasCredito = convertirDatoEntero(payload.getOrDefault("diasCredito", esCredito ? 30 : 0));
            BigDecimal pagoInicial = BigDecimal.ZERO;
            try {
                pagoInicial = new BigDecimal(String.valueOf(payload.getOrDefault("pagoInicial", "0")));
            } catch (Exception ignore) {
                pagoInicial = BigDecimal.ZERO;
            }
            if (pagoInicial.compareTo(BigDecimal.ZERO) < 0) {
                pagoInicial = BigDecimal.ZERO;
            }

            nota.setFecha(new java.util.Date());
            if (esCredito) {
                int diasCreditoFinal = Math.max(1, diasCredito);
                nota.setTipoPago("Credito");
                nota.setDiasCredito(diasCreditoFinal);
                nota.setDiasRestantes(diasCreditoFinal);
                nota.setEstadoVenta("Pendiente para venta");
                nota.setEstatus("Pendiente de pago");
                if (nota.getTotal() > 0) {
                    nota.setPorcentajePagado(pagoInicial.multiply(new BigDecimal("100"))
                            .divide(BigDecimal.valueOf(nota.getTotal()), 4, RoundingMode.HALF_UP)
                            .doubleValue());
                } else {
                    nota.setPorcentajePagado(0);
                }
            } else {
                nota.setTipoPago("Contado");
                nota.setDiasCredito(0);
                nota.setDiasRestantes(0);
                nota.setPorcentajePagado(100);
                nota.setEstadoVenta("Venta finalizada y pagada");
                nota.setEstatus("Suministrada");
            }

            boolean ok = notaVentaDAO.actualizar(nota);
            if (!ok) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "No se pudo convertir la cotizacion"));
            }

            BigDecimal totalNota = BigDecimal.valueOf(nota.getTotal()).setScale(2, RoundingMode.HALF_UP);
            BigDecimal pagoAplicado = BigDecimal.ZERO;
            if (esCredito && pagoInicial.compareTo(BigDecimal.ZERO) > 0) {
                if (pagoInicial.compareTo(totalNota) > 0) {
                    pagoInicial = totalNota;
                }
                Pago pago = new Pago();
                pago.setNotaVentaId(nota.getId());
                pago.setMonto(pagoInicial.doubleValue());
                pago.setMetodoPago("PAGO_INICIAL");
                pago.setReferencia("Inicial");
                pago.setNotas("Pago inicial registrado al convertir cotizacion a venta a credito");
                if (pagoDAO.registrarPago(pago)) {
                    pagoAplicado = pagoInicial.setScale(2, RoundingMode.HALF_UP);
                }
            }

            cronogramaProduccionDAO.asegurarRegistroVenta(nota.getId(), nota.getPlantaId(), nota.getFechaProgramadaSurtir());

            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("id", nota.getId());
            out.put("tipoPago", esCredito ? "Credito" : "Contado");
            out.put("estadoVenta", nota.getEstadoVenta());
            out.put("estatus", nota.getEstatus());
            out.put("pagoInicial", pagoAplicado);
            out.put("saldoPendiente", totalNota.subtract(pagoAplicado).max(BigDecimal.ZERO));
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @DeleteMapping("/api/venta/notas/{id}")
    @ResponseBody
    public ResponseEntity<?> apiEliminarNotaVenta(@PathVariable("id") int id, HttpSession session) {
        if (!validarSesionYRol(session, "VENTA")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            NotaVenta nota = notaVentaDAO.obtenerPorId(id);
            int plantaSesion = obtenerPlantaSesion(session);
            if (plantaSesion > 0 && nota != null && nota.getPlantaId() != plantaSesion) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Collections.singletonMap("message", "La nota no pertenece a tu concretera"));
            }
            boolean ok = notaVentaDAO.eliminar(id);
            return ResponseEntity.ok(Collections.singletonMap("success", ok));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/venta/pagos")
    @ResponseBody
    public ResponseEntity<?> apiVentaPagos(HttpSession session) {
        if (!validarSesionYRol(session, "VENTA")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int plantaSesion = obtenerPlantaSesion(session);
            List<NotaVenta> notas = filtrarNotasPorPlanta(notaVentaDAO.obtenerNotasConSaldoPendiente(), plantaSesion);
            // Solo ventas a credito con saldo pendiente.
            notas.removeIf(n -> {
                String tipoPago = n.getTipoPago() == null ? "" : n.getTipoPago().trim().toLowerCase();
                return !"credito".equals(tipoPago);
            });
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("notas", notas);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @PostMapping("/api/venta/pagos")
    @ResponseBody
    public ResponseEntity<?> apiRegistrarPagoVenta(@RequestBody Map<String, Object> payload, HttpSession session) {
        if (!validarSesionYRol(session, "VENTA")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int notaVentaId = convertirDatoEntero(payload.get("notaVentaId"));
            double monto = Double.parseDouble(String.valueOf(payload.get("monto")));
            String metodoPago = String.valueOf(payload.get("metodoPago"));
            String referencia = payload.get("referencia") != null ? String.valueOf(payload.get("referencia")) : null;
            String notas = payload.get("notas") != null ? String.valueOf(payload.get("notas")) : null;

            NotaVenta notaVenta = notaVentaDAO.obtenerPorId(notaVentaId);
            if (notaVenta == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "La nota de venta no existe"));
            }
            int plantaSesion = obtenerPlantaSesion(session);
            if (plantaSesion > 0 && notaVenta.getPlantaId() != plantaSesion) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Collections.singletonMap("message", "La nota no pertenece a tu concretera"));
            }
            List<Pago> pagosExistentes = pagoDAO.obtenerPagosPorNotaVenta(notaVentaId);
            double totalPagado = pagosExistentes.stream().mapToDouble(Pago::getMonto).sum();
            double saldoPendiente = notaVenta.getTotal() - totalPagado;
            if (monto <= 0 || monto > saldoPendiente) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "Monto invalido para el saldo pendiente"));
            }

            Pago pago = new Pago();
            pago.setNotaVentaId(notaVentaId);
            pago.setMonto(monto);
            pago.setMetodoPago(metodoPago);
            pago.setReferencia(referencia);
            pago.setNotas(notas);
            boolean ok = pagoDAO.registrarPago(pago);

            Map<String, Object> out = new HashMap<>();
            out.put("success", ok);
            out.put("nuevoSaldo", saldoPendiente - monto);
            out.put("pagoId", pago.getId());
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/venta/ventas")
    @ResponseBody
    public ResponseEntity<?> apiVentaVentas(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            HttpSession session) {
        if (!validarSesionYRol(session, "VENTA,ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int plantaSesion = obtenerPlantaSesion(session);
            List<NotaVenta> base = filtrarNotasPorPlanta(notaVentaDAO.listar(), plantaSesion);
            List<NotaVenta> filtradas = new ArrayList<>();
            for (NotaVenta n : base) {
                if (n == null) continue;
                boolean ventaContado = esVentaContadoFinalizada(n);
                boolean ventaCredito = esVentaCreditoOperativa(n);
                if (ventaContado || ventaCredito) {
                    filtradas.add(n);
                }
            }
            filtradas.sort((a, b) -> Integer.compare(b.getId(), a.getId()));
            int total = filtradas.size();
            int from = Math.max(0, (page - 1) * size);
            int to = Math.min(total, from + size);
            List<NotaVenta> ventas = from >= to ? new ArrayList<NotaVenta>() : filtradas.subList(from, to);
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("ventas", ventas);
            out.put("clientes", clienteDAO.obtenerTodos());
            out.put("formulas", new FormulasDAO().listarPorPlanta(plantaSesion));
            out.put("paginaActual", page);
            out.put("totalPaginas", Math.max(1, (int) Math.ceil((double) total / size)));
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @PostMapping("/api/venta/ventas")
    @ResponseBody
    public ResponseEntity<?> apiGuardarNuevaVenta(@RequestBody Map<String, Object> payload, HttpSession session) {
        if (!validarSesionYRol(session, "VENTA,ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int clienteId = convertirDatoEntero(payload.get("clienteId"));
            int formulaId = convertirDatoEntero(payload.get("formulaId"));
            BigDecimal m3 = new BigDecimal(String.valueOf(payload.getOrDefault("m3", "0")));
            if (clienteId <= 0 || formulaId <= 0 || m3.compareTo(BigDecimal.ZERO) <= 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "Cliente, formula y m3 son obligatorios"));
            }

            String ubicacion = String.valueOf(payload.getOrDefault("ubicacion", "")).trim();
            String fechaSuministroStr = String.valueOf(payload.getOrDefault("fechaSuministro", "")).trim();
            String fechaProgramadaStr = String.valueOf(payload.getOrDefault("fechaProgramadaSurtir", "")).trim();
            String clausulasPago = String.valueOf(payload.getOrDefault("clausulas", "")).trim();
            String clausulasSuministro = String.valueOf(payload.getOrDefault("clausulasGenerales", "")).trim();
            if (ubicacion.isEmpty() || fechaSuministroStr.isEmpty() || fechaProgramadaStr.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "Ubicacion, fecha de suministro y fecha programada son obligatorias"));
            }

            String tipoPago = String.valueOf(payload.getOrDefault("tipoPago", "Contado")).trim();
            boolean esCredito = "credito".equalsIgnoreCase(tipoPago);
            int diasCredito = convertirDatoEntero(payload.getOrDefault("diasCredito", esCredito ? 30 : 0));
            BigDecimal pagoInicial = BigDecimal.ZERO;
            try {
                pagoInicial = new BigDecimal(String.valueOf(payload.getOrDefault("pagoInicial", "0")));
            } catch (Exception ignore) {
                pagoInicial = BigDecimal.ZERO;
            }

            BigDecimal distanciaKm;
            try {
                distanciaKm = new BigDecimal(String.valueOf(payload.getOrDefault("distanciaKm", "30")));
            } catch (Exception ex) {
                distanciaKm = new BigDecimal("30");
            }
            String zonaComercial = String.valueOf(payload.getOrDefault("zonaComercial", "CENTRO")).trim();
            Integer viajes = convertirDatoEnteroSeguro(payload.get("viajes"));

            int plantaId = obtenerPlantaSesion(session);
            Map<String, Object> calculo = calcularPrecioFormulaVenta(
                    formulaId, m3, plantaId, distanciaKm, zonaComercial,
                    null, null, null, viajes, null, null);
            BigDecimal totalFormula = (BigDecimal) calculo.get("totalVenta");
            if (totalFormula == null || totalFormula.compareTo(BigDecimal.ZERO) <= 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "No se pudo calcular el precio de la formula"));
            }

            java.sql.Date fechaSuministro;
            try {
                fechaSuministro = java.sql.Date.valueOf(fechaSuministroStr);
            } catch (Exception ex) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "Fecha de suministro invalida (yyyy-MM-dd)"));
            }
            java.sql.Timestamp fechaProgramada = parseFechaProgramada(fechaProgramadaStr);
            if (fechaProgramada == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "Fecha programada invalida (yyyy-MM-ddTHH:mm)"));
            }

            NotaVenta nv = new NotaVenta();
            nv.setCliente(clienteId);
            nv.setFecha(new java.util.Date());
            nv.setTotal(totalFormula.doubleValue());
            nv.setTipoPago(esCredito ? "Credito" : "Contado");
            nv.setDiasCredito(esCredito ? Math.max(1, diasCredito) : 0);
            nv.setFormulaId(formulaId);
            nv.setEstadoVenta(esCredito ? "Pendiente para venta" : "Venta finalizada y pagada");
            nv.setEstatus(esCredito ? "Pendiente de pago" : "Suministrada");
            nv.setPlantaId(plantaId);
            nv.setOrigenCotizacion("formula");
            nv.setVolumenM3(m3.doubleValue());
            nv.setUbicacionSuministro(ubicacion);
            nv.setFechaSuministro(fechaSuministro);
            nv.setFechaProgramadaSurtir(fechaProgramada);
            nv.setClausulasPago(clausulasPago);
            nv.setClausulasSuministro(clausulasSuministro);

            int notaId = notaVentaDAO.insertarVentaFormula(nv);
            if (notaId <= 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "No se pudo guardar la venta"));
            }

            BigDecimal pagoInicialAplicado = BigDecimal.ZERO;
            if (esCredito && pagoInicial.compareTo(BigDecimal.ZERO) > 0) {
                if (pagoInicial.compareTo(totalFormula) > 0) {
                    pagoInicial = totalFormula;
                }
                Pago pago = new Pago();
                pago.setNotaVentaId(notaId);
                pago.setMonto(pagoInicial.doubleValue());
                pago.setMetodoPago("PAGO_INICIAL");
                pago.setReferencia("Inicial");
                pago.setNotas("Pago inicial registrado al crear venta a credito");
                if (pagoDAO.registrarPago(pago)) {
                    pagoInicialAplicado = pagoInicial;
                }
            }

            cronogramaProduccionDAO.asegurarRegistroVenta(notaId, plantaId, fechaProgramada);

            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("id", notaId);
            out.put("total", totalFormula);
            out.put("tipoPago", esCredito ? "Credito" : "Contado");
            out.put("pagoInicial", pagoInicialAplicado);
            out.put("saldoPendiente", totalFormula.subtract(pagoInicialAplicado));
            out.put("calculo", calculo);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/venta/pagos/historial/{notaVentaId}")
    @ResponseBody
    public ResponseEntity<?> apiVentaPagosHistorial(@PathVariable("notaVentaId") int notaVentaId, HttpSession session) {
        if (!validarSesionYRol(session, "VENTA,ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            NotaVenta nota = notaVentaDAO.obtenerPorId(notaVentaId);
            if (nota == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Collections.singletonMap("message", "Nota no encontrada"));
            }
            int plantaSesion = obtenerPlantaSesion(session);
            if (plantaSesion > 0 && nota.getPlantaId() != plantaSesion) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Collections.singletonMap("message", "Sin acceso a la nota"));
            }
            List<Pago> pagos = pagoDAO.obtenerPagosPorNotaVenta(notaVentaId);
            double totalPagado = pagos.stream().mapToDouble(Pago::getMonto).sum();
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("notaId", notaVentaId);
            out.put("total", nota.getTotal());
            out.put("totalPagado", totalPagado);
            out.put("saldoPendiente", Math.max(0.0, nota.getTotal() - totalPagado));
            out.put("pagos", pagos);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/admin/reportes/tabla")
    @ResponseBody
    public ResponseEntity<?> apiAdminReporteTabla(@RequestParam("tabla") String tabla, HttpSession session) {
        if (!validarSesionYRol(session, "ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            List<Map<String, Object>> rows = reportesDAO.obtenerDatosTabla(tabla);
            List<Concreteras> plantas = concreterasDAO.listarConcreteras();
            Map<String, String> plantaById = new HashMap<>();
            for (Concreteras p : plantas) {
                plantaById.put(String.valueOf(p.getId()), p.getNombre());
            }
            for (Map<String, Object> row : rows) {
                Object plantaRaw = row.get("planta_id");
                if (plantaRaw == null) plantaRaw = row.get("plantaId");
                if (plantaRaw == null) plantaRaw = row.get("id_planta");
                if (plantaRaw == null) plantaRaw = row.get("planta");
                String plantaNombre = "";
                if (plantaRaw != null) {
                    String key = String.valueOf(plantaRaw).trim();
                    if (!key.isEmpty()) {
                        plantaNombre = plantaById.getOrDefault(key, key);
                    }
                }
                if (plantaNombre.isEmpty()) plantaNombre = "N/D";
                row.put("planta", plantaNombre);
            }
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("tabla", tabla);
            out.put("rows", rows);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/venta/facturar")
    @ResponseBody
    public ResponseEntity<?> apiVentaFacturar(
            @RequestParam(name = "estado", required = false) String estado,
            @RequestParam(name = "fechaInicio", required = false) String fechaInicio,
            @RequestParam(name = "fechaFin", required = false) String fechaFin,
            @RequestParam(name = "pagina", defaultValue = "1") int pagina,
            HttpSession session) {
        if (!validarSesionYRol(session, "VENTA,CONTADURIA,ADMINISTRACION,ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            List<NotaVenta> ventas = notaVentaDAO.listarParaFacturar(estado, fechaInicio, fechaFin, pagina);
            ventas = filtrarNotasPorPlanta(ventas, obtenerPlantaSesion(session));
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("ventas", ventas);
            out.put("paginaActual", pagina);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @PostMapping("/api/venta/facturar")
    @ResponseBody
    public ResponseEntity<?> apiProcesarFacturasVenta(@RequestBody Map<String, Object> payload, HttpSession session) {
        if (!validarSesionYRol(session, "VENTA,CONTADURIA,ADMINISTRACION,ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            List<Integer> idsVentas = new ArrayList<>();
            Object idsObj = payload.get("idsVentas");
            if (idsObj instanceof List<?>) {
                for (Object obj : (List<?>) idsObj) {
                    int parsed = convertirDatoEntero(obj);
                    if (parsed > 0) idsVentas.add(parsed);
                }
            }
            String metodoPago = String.valueOf(payload.getOrDefault("metodoPago", "PUE"));
            String formaPago = String.valueOf(payload.getOrDefault("formaPago", "03"));
            String usoCFDI = String.valueOf(payload.getOrDefault("usoCFDI", "G03"));
            int plantaSesion = obtenerPlantaSesion(session);
            List<Integer> idsPermitidos = new ArrayList<>();
            for (Integer idVenta : idsVentas) {
                NotaVenta nv = notaVentaDAO.obtenerPorId(idVenta);
                if (nv != null && (plantaSesion <= 0 || nv.getPlantaId() == plantaSesion)) {
                    idsPermitidos.add(idVenta);
                }
            }
            try {
                facturaService.generarFacturas(idsPermitidos, metodoPago, formaPago, usoCFDI);
            } catch (Exception ex) {
                // Fallback local: pre-factura sin timbrado SAT
                for (Integer idVenta : idsPermitidos) {
                    notaVentaDAO.marcarComoFacturadaPrefactura(idVenta);
                }
            }
            return ResponseEntity.ok(Collections.singletonMap("success", true));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/venta/facturas/historial")
    @ResponseBody
    public ResponseEntity<?> apiVentaFacturasHistorial(HttpSession session) {
        if (!validarSesionYRol(session, "VENTA,CONTADURIA,ADMINISTRACION,ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int plantaSesion = obtenerPlantaSesion(session);
            List<NotaVenta> facturadas = filtrarNotasPorPlanta(notaVentaDAO.listarPorEstadoPaginado("Facturada", 1, 500), plantaSesion);
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("facturas", facturadas);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/venta/notas/{id}/pdf")
    public void apiVentaNotaPDF(@PathVariable("id") int id, HttpSession session, HttpServletResponse response) throws IOException {
        generarPdfNotaVenta(id, session, response, "Cotizacion");
    }

    @GetMapping("/api/venta/ventas/{id}/pdf")
    public void apiVentaVentaPDF(@PathVariable("id") int id, HttpSession session, HttpServletResponse response) throws IOException {
        generarPdfNotaVenta(id, session, response, "Venta");
    }

    @GetMapping("/api/venta/facturas/{id}/pdf")
    public void apiVentaFacturaPDF(@PathVariable("id") int id, HttpSession session, HttpServletResponse response) throws IOException {
        generarPdfNotaVenta(id, session, response, "Pre-factura");
    }

    @GetMapping("/api/venta/facturas/{id}/cfdi/contexto")
    @ResponseBody
    public ResponseEntity<?> apiCfdiContexto(@PathVariable("id") int id, HttpSession session) {
        if (!validarSesionYRol(session, "VENTA,CONTADURIA,ADMINISTRACION,ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            NotaVenta nota = notaVentaDAO.obtenerPorId(id);
            if (nota == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Collections.singletonMap("message", "Nota no encontrada"));
            }
            int plantaSesion = obtenerPlantaSesion(session);
            if (plantaSesion > 0 && nota.getPlantaId() != plantaSesion) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Collections.singletonMap("message", "Sin acceso a esta planta"));
            }
            Cliente cliente = clienteDAO.obtenerPorId(nota.getCliente());
            Concreteras planta = obtenerConcreteraPorId(nota.getPlantaId());
            Map<String, String> fiscalDefault = construirDatosFiscales(null, cliente, planta);

            Map<String, Object> out = new LinkedHashMap<>();
            out.put("success", true);
            out.put("notaId", nota.getId());
            out.put("clienteId", nota.getCliente());
            out.put("clienteNombre", cliente != null ? cliente.getNombre() : "");
            out.put("clienteCorreo", cliente != null ? cliente.getCorreo() : "");
            out.put("clienteTelefono", cliente != null ? cliente.getTelefono() : "");
            TotalesNotaVenta totalesNota = desglosarTotalesNotaVenta(nota);
            out.put("formula", obtenerNombreFormulaNota(nota));
            out.put("volumenM3", totalesNota.volumenM3);
            out.put("precioSinIvaM3", totalesNota.precioSinIvaM3.setScale(6, RoundingMode.HALF_UP));
            out.put("precioConIvaM3", totalesNota.precioConIvaM3.setScale(6, RoundingMode.HALF_UP));
            out.put("subtotal", totalesNota.totalSinIva.setScale(2, RoundingMode.HALF_UP));
            out.put("iva", totalesNota.iva.setScale(2, RoundingMode.HALF_UP));
            out.put("total", totalesNota.totalConIva.setScale(2, RoundingMode.HALF_UP));
            out.put("planta", planta != null ? planta.getNombre() : "");
            out.put("plantaDireccion", planta != null ? planta.getDireccion() : "");
            out.put("plantaTelefono", planta != null ? planta.getTelefono() : "");
            out.put("plantaCorreo", planta != null ? planta.getCorreo() : "");
            out.put("fiscalDefault", fiscalDefault);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @PostMapping("/api/venta/facturas/{id}/cfdi/generar-xml")
    @ResponseBody
    public ResponseEntity<?> apiGenerarCfdiXml(@PathVariable("id") int id,
                                               @RequestBody(required = false) Map<String, Object> payload,
                                               HttpSession session) {
        if (!validarSesionYRol(session, "VENTA,CONTADURIA,ADMINISTRACION,ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            NotaVenta nota = notaVentaDAO.obtenerPorId(id);
            if (nota == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Collections.singletonMap("message", "Nota no encontrada"));
            }
            int plantaSesion = obtenerPlantaSesion(session);
            if (plantaSesion > 0 && nota.getPlantaId() != plantaSesion) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Collections.singletonMap("message", "Sin acceso a esta planta"));
            }
            Cliente cliente = clienteDAO.obtenerPorId(nota.getCliente());
            Concreteras planta = obtenerConcreteraPorId(nota.getPlantaId());
            Map<String, String> fiscal = construirDatosFiscales(payload, cliente, planta);
            String xml = construirCfdi40Xml(nota, fiscal);
            Path xmlPath = guardarXmlCfdi(id, xml, false);
            actualizarEstadoNotaCfdi(id, "Pendiente timbrar", "Pendiente timbrar");
            registrarEventoCfdi(id, "XML_PRETIMBRADO", null, "PENDIENTE_TIMBRAR", "XML CFDI 4.0 generado: " + xmlPath.getFileName());

            Map<String, Object> out = new LinkedHashMap<>();
            out.put("success", true);
            out.put("estado", "Pendiente timbrar");
            out.put("archivo", xmlPath.getFileName().toString());
            out.put("rutaRelativa", "cfdi/" + xmlPath.getFileName().toString());
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/venta/facturas/{id}/cfdi/xml")
    public void apiDescargarCfdiXml(@PathVariable("id") int id, HttpSession session, HttpServletResponse response) throws IOException {
        if (!validarSesionYRol(session, "VENTA,CONTADURIA,ADMINISTRACION,ADMIN")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        NotaVenta nota = notaVentaDAO.obtenerPorId(id);
        if (nota == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        int plantaSesion = obtenerPlantaSesion(session);
        if (plantaSesion > 0 && nota.getPlantaId() != plantaSesion) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        try {
            Path path = buscarXmlCfdi(id, false);
            if (path == null) {
                String xml = construirCfdi40Xml(nota, construirDatosFiscales(null, clienteDAO.obtenerPorId(nota.getCliente()), obtenerConcreteraPorId(nota.getPlantaId())));
                path = guardarXmlCfdi(id, xml, false);
                actualizarEstadoNotaCfdi(id, "Pendiente timbrar", "Pendiente timbrar");
                registrarEventoCfdi(id, "XML_PRETIMBRADO", null, "PENDIENTE_TIMBRAR", "XML CFDI 4.0 autogenerado");
            }
            response.setContentType("application/xml; charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=" + path.getFileName().toString());
            response.getOutputStream().write(Files.readAllBytes(path));
        } catch (Exception ex) {
            ex.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/api/venta/facturas/{id}/cfdi/validar-xsd")
    @ResponseBody
    public ResponseEntity<?> apiValidarCfdiXsd(@PathVariable("id") int id, HttpSession session) {
        if (!validarSesionYRol(session, "VENTA,CONTADURIA,ADMINISTRACION,ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            NotaVenta nota = notaVentaDAO.obtenerPorId(id);
            if (nota == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Collections.singletonMap("message", "Nota no encontrada"));
            }
            int plantaSesion = obtenerPlantaSesion(session);
            if (plantaSesion > 0 && nota.getPlantaId() != plantaSesion) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Collections.singletonMap("message", "Sin acceso a esta planta"));
            }
            Path xmlPath = buscarXmlCfdi(id, false);
            if (xmlPath == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "Primero genera el XML CFDI 4.0"));
            }
            String xml = new String(Files.readAllBytes(xmlPath), StandardCharsets.UTF_8);
            Map<String, Object> valid = validarXmlCfdi40(xml, session);
            valid.put("success", true);
            return ResponseEntity.ok(valid);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @PostMapping("/api/venta/facturas/{id}/cfdi/importar-xml-timbrado")
    @ResponseBody
    public ResponseEntity<?> apiImportarXmlTimbrado(@PathVariable("id") int id,
                                                    @RequestBody Map<String, Object> payload,
                                                    HttpSession session) {
        if (!validarSesionYRol(session, "VENTA,CONTADURIA,ADMINISTRACION,ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            NotaVenta nota = notaVentaDAO.obtenerPorId(id);
            if (nota == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Collections.singletonMap("message", "Nota no encontrada"));
            }
            int plantaSesion = obtenerPlantaSesion(session);
            if (plantaSesion > 0 && nota.getPlantaId() != plantaSesion) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Collections.singletonMap("message", "Sin acceso a esta planta"));
            }
            String xmlTimbrado = String.valueOf(payload.getOrDefault("xmlTimbrado", "")).trim();
            if (xmlTimbrado.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "XML timbrado vacio"));
            }
            String uuid = extraerUuidTimbrado(xmlTimbrado);
            if (uuid == null || uuid.trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "No se detecto UUID en el XML timbrado"));
            }
            Path path = guardarXmlCfdi(id, xmlTimbrado, true);
            actualizarEstadoNotaCfdi(id, "Facturada", "Facturada");
            registrarEventoCfdi(id, "IMPORT_XML_TIMBRADO", uuid, "TIMBRADA", "XML timbrado importado: " + path.getFileName());

            Map<String, Object> out = new LinkedHashMap<>();
            out.put("success", true);
            out.put("uuid", uuid);
            out.put("estado", "Timbrada");
            out.put("archivo", path.getFileName().toString());
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @PostMapping("/api/venta/facturas/{id}/cfdi/timbrar-1click")
    @ResponseBody
    public ResponseEntity<?> apiTimbrarCfdi1Click(@PathVariable("id") int id,
                                                  @RequestBody(required = false) Map<String, Object> payload,
                                                  HttpSession session) {
        if (!validarSesionYRol(session, "VENTA,CONTADURIA,ADMINISTRACION,ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            NotaVenta nota = notaVentaDAO.obtenerPorId(id);
            if (nota == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Collections.singletonMap("message", "Nota no encontrada"));
            }
            int plantaSesion = obtenerPlantaSesion(session);
            if (plantaSesion > 0 && nota.getPlantaId() != plantaSesion) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Collections.singletonMap("message", "Sin acceso a esta planta"));
            }
            String metodoPago = String.valueOf((payload != null ? payload.getOrDefault("metodoPago", "PUE") : "PUE"));
            String formaPago = String.valueOf((payload != null ? payload.getOrDefault("formaPago", "03") : "03"));
            String usoCFDI = String.valueOf((payload != null ? payload.getOrDefault("usoCFDI", "G03") : "G03"));
            try {
                facturaService.generarFacturas(Collections.singletonList(id), metodoPago, formaPago, usoCFDI);
                registrarEventoCfdi(id, "TIMBRAR_1CLICK", null, "TIMBRADO_SOLICITADO", "Timbrado 1 clic ejecutado por API SAT/PAC");
                Map<String, Object> out = new LinkedHashMap<>();
                out.put("success", true);
                out.put("message", "Timbrado 1 clic ejecutado. Verifica el XML timbrado y UUID con tu PAC.");
                return ResponseEntity.ok(out);
            } catch (Exception ex) {
                actualizarEstadoNotaCfdi(id, "Pendiente timbrar", "Pendiente timbrar");
                registrarEventoCfdi(id, "TIMBRAR_1CLICK_ERROR", null, "PENDIENTE_TIMBRAR", "Error timbrado 1 clic: " + ex.getMessage());
                Map<String, Object> out = new LinkedHashMap<>();
                out.put("success", true);
                out.put("timbrado", false);
                out.put("estado", "Pendiente timbrar");
                out.put("message", "No se logro timbrar en 1 clic. Genera XML y usa Importar XML timbrado.");
                return ResponseEntity.ok(out);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/venta/pagos/recibo/{id}/pdf")
    public void apiVentaPagoReciboPDF(@PathVariable("id") int id, HttpSession session, HttpServletResponse response) throws IOException {
        if (!validarSesionYRol(session, "VENTA")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        Pago pago = pagoDAO.obtenerPagoPorId(id);
        if (pago == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        NotaVenta nota = notaVentaDAO.obtenerPorId(pago.getNotaVentaId());
        if (nota == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        int plantaSesion = obtenerPlantaSesion(session);
        if (plantaSesion > 0 && nota.getPlantaId() != plantaSesion) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        List<Pago> pagosNota = pagoDAO.obtenerPagosPorNotaVenta(nota.getId());
        double totalPagado = pagosNota.stream().mapToDouble(Pago::getMonto).sum();
        double saldo = Math.max(0, nota.getTotal() - totalPagado);
        Cliente cli = clienteDAO.obtenerPorId(nota.getCliente());

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "inline; filename=recibo_pago_" + id + ".pdf");
        try {
            Document doc = new Document();
            PdfWriter.getInstance(doc, response.getOutputStream());
            doc.open();
            Map<String, String> encabezado = new LinkedHashMap<>();
            encabezado.put("No. Recibo", String.valueOf(pago.getId()));
            encabezado.put("Fecha", String.valueOf(pago.getFechaRegistro()));
            encabezado.put("No. Nota", String.valueOf(nota.getId()));
            encabezado.put("Metodo", nvl(pago.getMetodoPago()));

            Map<String, String> cliente = new LinkedHashMap<>();
            cliente.put("Cliente", cli != null ? cli.getNombre() : String.valueOf(nota.getCliente()));
            cliente.put("Contacto", cli != null ? nvl(cli.getTelefono()) : "");
            cliente.put("Direccion de entrega", "");
            cliente.put("Referencia", nvl(pago.getReferencia()));

            List<String[]> detalle = new ArrayList<>();
            detalle.add(new String[]{"1.00", "RECIBO", "Pago aplicado a nota " + nota.getId(), formatMoney(pago.getMonto()), formatMoney(pago.getMonto())});

            renderFichaPdf(doc, session, "RECIBO DE PAGO", encabezado, cliente, detalle,
                    pago.getMonto(), 0.0, pago.getMonto(), "Entrego", "Recibio", "Vo.Bo.", nota.getPlantaId());
            doc.close();
        } catch (Exception ex) {
            ex.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/api/venta/agenda")
    @ResponseBody
    public ResponseEntity<?> apiVentaAgenda(HttpSession session) {
        if (!validarSesionYRol(session, "VENTA,GERENTE,GERENTE_PRODUCCION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int planta = obtenerPlantaSesion(session);
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("cronograma", cronogramaProduccionDAO.listarPorPlanta(planta));
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    private void generarPdfNotaVenta(int notaId, HttpSession session, HttpServletResponse response, String titulo) throws IOException {
        if (!validarSesionYRol(session, "VENTA,CONTADURIA,ADMINISTRACION,ADMIN")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        NotaVenta nota = notaVentaDAO.obtenerPorId(notaId);
        if (nota == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        int plantaSesion = obtenerPlantaSesion(session);
        if (plantaSesion > 0 && nota.getPlantaId() != plantaSesion) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        Cliente cli = clienteDAO.obtenerPorId(nota.getCliente());
        List<Pago> pagos = pagoDAO.obtenerPagosPorNotaVenta(notaId);
        double totalPagado = pagos.stream().mapToDouble(Pago::getMonto).sum();
        double saldo = Math.max(0, nota.getTotal() - totalPagado);
        String formulaNombre = obtenerNombreFormulaNota(nota);
        TotalesNotaVenta totalesNota = desglosarTotalesNotaVenta(nota);
        double volumenPdf = totalesNota.volumenM3.doubleValue();
        String volumenM3Txt = formatVolumenM3(volumenPdf);
        BigDecimal subtotalBd = totalesNota.totalSinIva.setScale(2, RoundingMode.HALF_UP);
        BigDecimal ivaBd = totalesNota.iva.setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalConIvaBd = totalesNota.totalConIva.setScale(2, RoundingMode.HALF_UP);
        BigDecimal precioSinIvaM3Bd = totalesNota.precioSinIvaM3.setScale(2, RoundingMode.HALF_UP);
        BigDecimal precioConIvaM3Bd = totalesNota.precioConIvaM3.setScale(2, RoundingMode.HALF_UP);
        boolean esCotizacionOVenta = "Cotizacion".equalsIgnoreCase(titulo) || "Venta".equalsIgnoreCase(titulo);
        BigDecimal subtotalPdfBd = subtotalBd;
        BigDecimal ivaPdfBd = ivaBd;
        BigDecimal totalPdfBd = totalConIvaBd;
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "inline; filename=" + titulo.toLowerCase().replace(" ", "_") + "_" + notaId + ".pdf");
        try {
            Rectangle pageSize = esCotizacionOVenta
                    ? PageSize.LEGAL
                    : PageSize.LETTER;
            Document doc = new Document(pageSize, 22f, 22f, 18f, 18f);
            PdfWriter.getInstance(doc, response.getOutputStream());
            doc.open();
            if ("Pre-factura".equalsIgnoreCase(titulo)) {
                agregarLogoPDF(doc, session);
                doc.add(new Paragraph(titulo.toUpperCase()));
                Paragraph pCompanyPref = new Paragraph(construirBloqueEmpresa(session, nota.getPlantaId()), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.BLACK));
                pCompanyPref.setSpacingAfter(8f);
                doc.add(pCompanyPref);
                doc.add(new Paragraph("Folio interno: " + nota.getId()));
                doc.add(new Paragraph("Fecha: " + nota.getFecha()));
                doc.add(new Paragraph("Cliente: " + (cli != null ? cli.getNombre() : nota.getCliente())));
                doc.add(new Paragraph("Tipo pago: " + nota.getTipoPago()));
                doc.add(new Paragraph("Estado: " + nota.getEstadoVenta()));
                doc.add(new Paragraph("Formula: " + formulaNombre));
                doc.add(new Paragraph("Volumen (m3): " + volumenM3Txt));
                doc.add(new Paragraph("Direccion de entrega: " + nvl(nota.getUbicacionSuministro())));
                doc.add(new Paragraph("Subtotal: " + formatMoney(subtotalBd.doubleValue())));
                doc.add(new Paragraph("IVA 16%: " + formatMoney(ivaBd.doubleValue())));
                doc.add(new Paragraph("Total: " + formatMoney(totalConIvaBd.doubleValue())));
                doc.add(new Paragraph("Pagado: $" + totalPagado));
                doc.add(new Paragraph("Saldo: $" + saldo));
                doc.add(new Paragraph(" "));
                doc.add(new Paragraph("Firma vendedor: __________________________"));
                doc.add(new Paragraph("Firma cliente:  __________________________"));
            } else {
                Map<String, String> encabezado = new LinkedHashMap<>();
                encabezado.put("No. Documento", String.valueOf(nota.getId()));
                encabezado.put("Fecha", String.valueOf(nota.getFecha()));
                encabezado.put("Estado", nvl(nota.getEstadoVenta()));
                encabezado.put("Tipo pago", nvl(nota.getTipoPago()));
                encabezado.put("Formula", formulaNombre);
                encabezado.put("Volumen m3", volumenM3Txt);

                Map<String, String> cliente = new LinkedHashMap<>();
                cliente.put("Cliente", cli != null ? cli.getNombre() : String.valueOf(nota.getCliente()));
                cliente.put("Obra", "");
                cliente.put("Direccion de entrega", nvl(nota.getUbicacionSuministro()));
                cliente.put("Contacto", cli != null ? nvl(cli.getTelefono()) : "");

                List<String[]> detalle = new ArrayList<>();
                detalle.add(new String[]{volumenM3Txt, titulo.toUpperCase(),
                        "Concreto premezclado | Formula: " + formulaNombre,
                        formatMoney(precioSinIvaM3Bd.doubleValue()),
                        formatMoney(subtotalPdfBd.doubleValue())});
                renderFichaPdf(doc, session, titulo.toUpperCase() + " DE CONCRETO PREMEZCLADO",
                        encabezado, cliente, detalle, subtotalPdfBd.doubleValue(), ivaPdfBd.doubleValue(), totalPdfBd.doubleValue(), "Entrego", "Recibio", "Vo.Bo.", nota.getPlantaId());
                if (esCotizacionOVenta) {
                    agregarCondicionesCotizacionVentaPdf(doc);
                }
            }
            doc.close();
        } catch (Exception ex) {
            ex.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private void renderFichaPdf(Document doc,
                                HttpSession session,
                                String titulo,
                                Map<String, String> encabezado,
                                Map<String, String> cliente,
                                List<String[]> detalle,
                                double subtotal,
                                double iva,
                                double total,
                                String firmaUno,
                                String firmaDos,
                                String firmaTres,
                                Integer plantaPreferida) throws Exception {
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, PDF_BLUE);
        Font companyFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, BaseColor.BLACK);
        Font normal = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK);
        Font thFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.WHITE);
        Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, BaseColor.BLACK);
        Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 9, BaseColor.BLACK);

        agregarLogoPDF(doc, session);

        Paragraph pTitle = new Paragraph(titulo, titleFont);
        pTitle.setAlignment(Element.ALIGN_CENTER);
        pTitle.setSpacingAfter(4f);
        doc.add(pTitle);

        Paragraph pCompany = new Paragraph(construirBloqueEmpresa(session, plantaPreferida), companyFont);
        pCompany.setSpacingAfter(5f);
        doc.add(pCompany);

        PdfPTable tHead = new PdfPTable(4);
        tHead.setWidthPercentage(100f);
        tHead.setSpacingAfter(5f);
        tHead.setWidths(new float[]{20f, 30f, 20f, 30f});
        for (Map.Entry<String, String> e : encabezado.entrySet()) {
            addCell(tHead, e.getKey() + ":", labelFont, BaseColor.WHITE, Element.ALIGN_LEFT);
            addCell(tHead, nvl(e.getValue()), valueFont, BaseColor.WHITE, Element.ALIGN_LEFT);
        }
        if (encabezado.size() % 2 != 0) {
            addCell(tHead, "", valueFont, BaseColor.WHITE, Element.ALIGN_LEFT);
            addCell(tHead, "", valueFont, BaseColor.WHITE, Element.ALIGN_LEFT);
        }
        doc.add(tHead);

        addSectionTitle(doc, "DATOS DEL CLIENTE");
        PdfPTable tCli = new PdfPTable(4);
        tCli.setWidthPercentage(100f);
        tCli.setSpacingAfter(5f);
        tCli.setWidths(new float[]{20f, 54f, 8f, 18f});
        for (Map.Entry<String, String> e : cliente.entrySet()) {
            addCell(tCli, e.getKey() + ":", labelFont, BaseColor.WHITE, Element.ALIGN_LEFT);
            addCell(tCli, nvl(e.getValue()), valueFont, BaseColor.WHITE, Element.ALIGN_LEFT);
            addCell(tCli, "", valueFont, BaseColor.WHITE, Element.ALIGN_LEFT);
            addCell(tCli, "", valueFont, BaseColor.WHITE, Element.ALIGN_LEFT);
        }
        doc.add(tCli);

        addSectionTitle(doc, "DETALLE");
        PdfPTable tDet = new PdfPTable(5);
        tDet.setWidthPercentage(100f);
        tDet.setSpacingAfter(4f);
        tDet.setWidths(new float[]{12f, 16f, 38f, 16f, 18f});
        String tituloUpper = titulo == null ? "" : titulo.toUpperCase(Locale.ROOT);
        boolean esCotOVenta = tituloUpper.contains("COTIZACION") || tituloUpper.contains("VENTA DE CONCRETO PREMEZCLADO");
        addCell(tDet, "Cantidad", thFont, PDF_BLUE, Element.ALIGN_CENTER);
        addCell(tDet, "Tipo / FC", thFont, PDF_BLUE, Element.ALIGN_CENTER);
        addCell(tDet, "Descripcion", thFont, PDF_BLUE, Element.ALIGN_CENTER);
        addCell(tDet, esCotOVenta ? "Precio/m3" : "Precio", thFont, PDF_BLUE, Element.ALIGN_CENTER);
        addCell(tDet, "Importe", thFont, PDF_BLUE, Element.ALIGN_CENTER);
        for (String[] row : detalle) {
            String cantidadTxt = row.length > 0 ? nvl(row[0]) : "";
            if (esCotOVenta) {
                cantidadTxt = formatearCantidadPdf(cantidadTxt);
            }
            addCell(tDet, cantidadTxt, valueFont, BaseColor.WHITE, Element.ALIGN_CENTER);
            addCell(tDet, row.length > 1 ? nvl(row[1]) : "", valueFont, BaseColor.WHITE, Element.ALIGN_LEFT);
            addCell(tDet, row.length > 2 ? nvl(row[2]) : "", valueFont, BaseColor.WHITE, Element.ALIGN_LEFT);
            addCell(tDet, row.length > 3 ? nvl(row[3]) : "", valueFont, BaseColor.WHITE, Element.ALIGN_RIGHT);
            addCell(tDet, row.length > 4 ? nvl(row[4]) : "", valueFont, BaseColor.WHITE, Element.ALIGN_RIGHT);
        }
        doc.add(tDet);

        double subtotalOut = subtotal;
        double ivaOut = iva;
        double totalOut = total;
        if (esCotOVenta && subtotalOut > 0 && ivaOut <= 0.0d) {
            BigDecimal sb = BigDecimal.valueOf(subtotalOut).setScale(2, RoundingMode.HALF_UP);
            ivaOut = sb.multiply(new BigDecimal("0.16")).setScale(2, RoundingMode.HALF_UP).doubleValue();
            totalOut = sb.add(BigDecimal.valueOf(ivaOut)).setScale(2, RoundingMode.HALF_UP).doubleValue();
        }

        PdfPTable tTot = new PdfPTable(2);
        tTot.setWidthPercentage(42f);
        tTot.setHorizontalAlignment(Element.ALIGN_RIGHT);
        tTot.setSpacingAfter(esCotOVenta ? 2f : 8f);
        tTot.setWidths(new float[]{55f, 45f});
        addCell(tTot, "Subtotal:", labelFont, new BaseColor(236, 240, 246), Element.ALIGN_RIGHT);
        addCell(tTot, formatMoney(subtotalOut), valueFont, BaseColor.WHITE, Element.ALIGN_RIGHT);
        addCell(tTot, "IVA 16%:", labelFont, new BaseColor(236, 240, 246), Element.ALIGN_RIGHT);
        addCell(tTot, formatMoney(ivaOut), valueFont, BaseColor.WHITE, Element.ALIGN_RIGHT);
        addCell(tTot, "TOTAL:", labelFont, new BaseColor(220, 228, 240), Element.ALIGN_RIGHT);
        addCell(tTot, formatMoney(totalOut), labelFont, BaseColor.WHITE, Element.ALIGN_RIGHT);
        doc.add(tTot);

        if (!esCotOVenta) {
            PdfPTable tFirmas = new PdfPTable(3);
            tFirmas.setWidthPercentage(100f);
            tFirmas.setWidths(new float[]{33f, 33f, 34f});
            addSignatureCell(tFirmas, nvl(firmaUno), normal);
            addSignatureCell(tFirmas, nvl(firmaDos), normal);
            addSignatureCell(tFirmas, nvl(firmaTres), normal);
            doc.add(tFirmas);
        }
    }

    private void addSectionTitle(Document doc, String text) throws Exception {
        Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, BaseColor.WHITE);
        PdfPTable t = new PdfPTable(1);
        t.setWidthPercentage(100f);
        t.setSpacingBefore(2f);
        t.setSpacingAfter(3f);
        PdfPCell cell = new PdfPCell(new Phrase(text, sectionFont));
        cell.setBackgroundColor(PDF_BLUE);
        cell.setPadding(5f);
        cell.setBorder(Rectangle.NO_BORDER);
        t.addCell(cell);
        doc.add(t);
    }

    private void addCell(PdfPTable table, String text, Font font, BaseColor bg, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(nvl(text), font));
        cell.setHorizontalAlignment(align);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBackgroundColor(bg);
        cell.setPadding(5f);
        table.addCell(cell);
    }

    private void addSignatureCell(PdfPTable table, String label, Font font) {
        PdfPCell c = new PdfPCell();
        c.setBorder(Rectangle.NO_BORDER);
        c.setPaddingTop(12f);
        c.setPaddingBottom(6f);
        Paragraph p1 = new Paragraph(label, font);
        p1.setAlignment(Element.ALIGN_CENTER);
        Paragraph p2 = new Paragraph("__________________________", font);
        p2.setAlignment(Element.ALIGN_CENTER);
        p2.setSpacingBefore(24f);
        c.addElement(p1);
        c.addElement(p2);
        table.addCell(c);
    }

    private String formatMoney(double value) {
        return String.format(Locale.US, "$%,.2f", value);
    }

    private String formatMoney(BigDecimal value) {
        return formatMoney(value == null ? 0.0 : value.doubleValue());
    }

    private String formatearCantidadPdf(String valor) {
        String txt = nvl(valor).trim();
        if (txt.isEmpty()) {
            return "";
        }
        try {
            BigDecimal cantidad = new BigDecimal(txt).stripTrailingZeros();
            if (cantidad.scale() < 0) {
                cantidad = cantidad.setScale(0, RoundingMode.UNNECESSARY);
            }
            return cantidad.toPlainString();
        } catch (Exception ex) {
            return txt;
        }
    }

    private String nvl(Object v) {
        return v == null ? "" : String.valueOf(v);
    }

    private String csv(Object v) {
        String s = nvl(v).replace("\"", "\"\"");
        return "\"" + s + "\"";
    }

    private String obtenerNombreCliente(Integer clienteId) {
        if (clienteId == null || clienteId <= 0) {
            return "";
        }
        try {
            Cliente c = clienteDAO.obtenerPorId(clienteId);
            return c != null ? nvl(c.getNombre()) : String.valueOf(clienteId);
        } catch (Exception ex) {
            return String.valueOf(clienteId);
        }
    }

    private String construirBloqueEmpresa(HttpSession session, Integer plantaPreferida) {
        int plantaId = (plantaPreferida != null && plantaPreferida > 0) ? plantaPreferida : obtenerPlantaSesion(session);
        if (plantaId <= 0) {
            return PDF_EMPRESA_BLOQUE;
        }
        try {
            Concreteras concretera = concreterasDAO.obtenerPorId(plantaId);
            if (concretera == null) {
                return PDF_EMPRESA_BLOQUE;
            }
            String nombre = (concretera.getNombre() == null || concretera.getNombre().trim().isEmpty())
                    ? "SASVK S.A DE C.V" : concretera.getNombre().trim();
            String rfc = (concretera.getRfc() == null || concretera.getRfc().trim().isEmpty())
                    ? "N/A" : concretera.getRfc().trim().toUpperCase(Locale.ROOT);
            String direccion = (concretera.getDireccion() == null || concretera.getDireccion().trim().isEmpty())
                    ? "N/A" : concretera.getDireccion().trim();
            String telefono = (concretera.getTelefono() == null || concretera.getTelefono().trim().isEmpty())
                    ? "N/A" : concretera.getTelefono().trim();
            String correo = (concretera.getCorreo() == null || concretera.getCorreo().trim().isEmpty())
                    ? "N/A" : concretera.getCorreo().trim();
            return nombre
                    + "\nRFC: " + rfc
                    + "\nDIRECCION: " + direccion
                    + "\nTEL: " + telefono
                    + "\nCORREO: " + correo;
        } catch (Exception ex) {
            return PDF_EMPRESA_BLOQUE;
        }
    }

    private void agregarCondicionesCotizacionVentaPdf(Document doc) throws Exception {
        Font smallTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 6, BaseColor.BLACK);
        Font smallBody = FontFactory.getFont(FontFactory.HELVETICA, 5, BaseColor.BLACK);
        Font normal = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK);

        PdfPTable tFirmas = new PdfPTable(3);
        tFirmas.setWidthPercentage(100f);
        tFirmas.setWidths(new float[]{33f, 33f, 34f});
        addSignatureCell(tFirmas, "Entrego", normal);
        addSignatureCell(tFirmas, "Recibio", normal);
        addSignatureCell(tFirmas, "Vo.Bo.", normal);
        doc.add(tFirmas);

        Paragraph space = new Paragraph(" ");
        space.setSpacingBefore(2f);
        doc.add(space);

        Paragraph t1 = new Paragraph("CONDICIONES COMERCIALES Y DE SUMINISTRO", smallTitle);
        t1.setSpacingBefore(1f);
        t1.setSpacingAfter(1f);
        doc.add(t1);

        PdfPTable tCols = new PdfPTable(2);
        tCols.setWidthPercentage(100f);
        tCols.setWidths(new float[]{50f, 50f});
        tCols.setSpacingBefore(1f);

        PdfPCell left = new PdfPCell();
        left.setBorder(Rectangle.NO_BORDER);
        left.setPadding(2f);
        Paragraph pPago = new Paragraph(PDF_CONDICIONES_PAGO, smallBody);
        pPago.setLeading(5.8f);
        left.addElement(pPago);

        PdfPCell right = new PdfPCell();
        right.setBorder(Rectangle.NO_BORDER);
        right.setPadding(2f);
        Paragraph pSuministro = new Paragraph(PDF_CONDICIONES_SUMINISTRO, smallBody);
        pSuministro.setLeading(5.8f);
        right.addElement(pSuministro);
        Paragraph pExtra = new Paragraph(PDF_CONDICIONES_EXTRA, smallBody);
        pExtra.setLeading(5.8f);
        pExtra.setSpacingBefore(1f);
        right.addElement(pExtra);

        tCols.addCell(left);
        tCols.addCell(right);
        doc.add(tCols);
    }

    private String formatVolumenM3(double volumen) {
        if (volumen <= 0) {
            return "0.000";
        }
        return String.format(Locale.US, "%.3f", volumen);
    }

    private static final BigDecimal IVA_TASA_GENERAL = new BigDecimal("0.16");
    private static final BigDecimal IVA_FACTOR_GENERAL = BigDecimal.ONE.add(IVA_TASA_GENERAL);

    private static class TotalesNotaVenta {
        private final BigDecimal totalSinIva;
        private final BigDecimal iva;
        private final BigDecimal totalConIva;
        private final BigDecimal precioSinIvaM3;
        private final BigDecimal precioConIvaM3;
        private final BigDecimal volumenM3;

        private TotalesNotaVenta(BigDecimal totalSinIva,
                                 BigDecimal iva,
                                 BigDecimal totalConIva,
                                 BigDecimal precioSinIvaM3,
                                 BigDecimal precioConIvaM3,
                                 BigDecimal volumenM3) {
            this.totalSinIva = totalSinIva;
            this.iva = iva;
            this.totalConIva = totalConIva;
            this.precioSinIvaM3 = precioSinIvaM3;
            this.precioConIvaM3 = precioConIvaM3;
            this.volumenM3 = volumenM3;
        }
    }

    private TotalesNotaVenta desglosarTotalesNotaVenta(NotaVenta nota) {
        BigDecimal totalConIva = nota != null
                ? BigDecimal.valueOf(nota.getTotal()).setScale(6, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(6, RoundingMode.HALF_UP);
        if (totalConIva.compareTo(BigDecimal.ZERO) < 0) {
            totalConIva = BigDecimal.ZERO.setScale(6, RoundingMode.HALF_UP);
        }

        BigDecimal totalSinIva = totalConIva.divide(IVA_FACTOR_GENERAL, 6, RoundingMode.HALF_UP);
        BigDecimal iva = totalConIva.subtract(totalSinIva).setScale(6, RoundingMode.HALF_UP);
        BigDecimal volumen = BigDecimal.valueOf(resolverVolumenParaPdf(nota)).setScale(3, RoundingMode.HALF_UP);
        if (volumen.compareTo(BigDecimal.ZERO) <= 0) {
            volumen = BigDecimal.ONE.setScale(3, RoundingMode.HALF_UP);
        }
        BigDecimal precioSinIvaM3 = totalSinIva.divide(volumen, 6, RoundingMode.HALF_UP);
        BigDecimal precioConIvaM3 = totalConIva.divide(volumen, 6, RoundingMode.HALF_UP);
        return new TotalesNotaVenta(totalSinIva, iva, totalConIva, precioSinIvaM3, precioConIvaM3, volumen);
    }

    private double resolverVolumenParaPdf(NotaVenta nota) {
        if (nota != null && nota.getVolumenM3() != null && nota.getVolumenM3() > 0) {
            return nota.getVolumenM3();
        }
        return 0d;
    }

    private String obtenerNombreFormulaNota(NotaVenta nota) {
        if (nota == null || nota.getFormulaId() == null || nota.getFormulaId() <= 0) {
            return "N/A";
        }
        Integer planta = nota.getPlantaId() > 0 ? nota.getPlantaId() : null;
        for (Formula f : new FormulasDAO().listarPorPlanta(planta)) {
            if (f != null && f.getId() != null && f.getId().intValue() == nota.getFormulaId().intValue()) {
                return nvl(f.getNombreFormula()).isEmpty() ? ("ID " + nota.getFormulaId()) : f.getNombreFormula();
            }
        }
        return "ID " + nota.getFormulaId();
    }

    private Map<String, Object> calcularPrecioFormulaGasto(int formulaId, BigDecimal volumenM3, int plantaId) {
        BigDecimal volumen = (volumenM3 == null || volumenM3.compareTo(BigDecimal.ZERO) <= 0) ? BigDecimal.ONE : volumenM3;
        Formula formula = null;
        for (Formula f : new FormulasDAO().listarPorPlanta(plantaId)) {
            if (f.getId() != null && f.getId() == formulaId) {
                formula = f;
                break;
            }
        }
        if (formula == null) {
            throw new IllegalArgumentException("Formula no encontrada");
        }

        List<Agregado> agregados = plantaId > 0 ? new AgregadoDAO().obtenerPorPlanta(plantaId) : new AgregadoDAO().obtenerTodos();
        BigDecimal costoMateriaPrimaM3 = BigDecimal.ZERO;
        List<Map<String, Object>> detalle = new ArrayList<>();

        costoMateriaPrimaM3 = costoMateriaPrimaM3.add(calcularComponenteFormula(detalle, agregados, "ARENA", formula.getArena(), false));
        costoMateriaPrimaM3 = costoMateriaPrimaM3.add(calcularComponenteFormula(detalle, agregados, "GRAVA", formula.getGrava(), false));
        costoMateriaPrimaM3 = costoMateriaPrimaM3.add(calcularComponenteFormula(detalle, agregados, "CEMENTO", formula.getCemento(), false));
        costoMateriaPrimaM3 = costoMateriaPrimaM3.add(calcularComponenteFormula(detalle, agregados, "AGUA", formula.getAgua(), true));
        costoMateriaPrimaM3 = costoMateriaPrimaM3.add(calcularComponenteFormula(detalle, agregados, "ADITIVO1", formula.getAditivo1(), true));
        costoMateriaPrimaM3 = costoMateriaPrimaM3.add(calcularComponenteFormula(detalle, agregados, "ADITIVO2", formula.getAditivo2(), true));
        costoMateriaPrimaM3 = costoMateriaPrimaM3.add(calcularComponenteFormula(detalle, agregados, "ADITIVO3", formula.getAditivo3(), true));
        costoMateriaPrimaM3 = costoMateriaPrimaM3.add(calcularComponenteFormula(detalle, agregados, "DIESEL", formula.getDiesel(), true));
        costoMateriaPrimaM3 = costoMateriaPrimaM3.add(calcularComponenteFormulaMl(detalle, agregados, "D46", formula.getD46()));
        costoMateriaPrimaM3 = costoMateriaPrimaM3.add(calcularComponenteFormulaMl(detalle, agregados, "B19", formula.getB19()));
        costoMateriaPrimaM3 = costoMateriaPrimaM3.add(calcularComponenteFormula(detalle, agregados, "GRAVA_3_4", formula.getGrava34(), false));
        costoMateriaPrimaM3 = costoMateriaPrimaM3.add(calcularComponenteFormula(detalle, agregados, "GRAVA_3_8", formula.getGrava38(), false));

        BigDecimal costoM3 = costoMateriaPrimaM3;
        BigDecimal totalVenta = costoM3.multiply(volumen);

        Map<String, Object> out = new HashMap<>();
        out.put("formulaId", formulaId);
        out.put("nombreFormula", formula.getNombreFormula());
        out.put("volumenM3", volumen);
        out.put("costoMedioM3", costoMateriaPrimaM3);
        out.put("costoM3", costoM3);
        out.put("totalVenta", totalVenta);
        out.put("detalle", detalle);
        return out;
    }

    private Map<String, Object> calcularPrecioFormulaVenta(int formulaId,
                                                           BigDecimal volumenM3,
                                                           int plantaId,
                                                           BigDecimal distanciaKm,
                                                           String zonaComercial,
                                                           BigDecimal costoOperacionM3Override,
                                                           BigDecimal costoKmExcedenteOverride,
                                                           BigDecimal kmIncluidosOverride,
                                                           Integer viajesOverride,
                                                           BigDecimal utilidadOverride,
                                                           BigDecimal ivaOverride) {
        BigDecimal volumen = (volumenM3 == null || volumenM3.compareTo(BigDecimal.ZERO) <= 0) ? BigDecimal.ONE : volumenM3;
        BigDecimal distancia = (distanciaKm == null || distanciaKm.compareTo(BigDecimal.ZERO) < 0) ? BigDecimal.ZERO : distanciaKm;

        Formula formula = null;
        for (Formula f : new FormulasDAO().listarPorPlanta(plantaId)) {
            if (f.getId() != null && f.getId() == formulaId) {
                formula = f;
                break;
            }
        }
        if (formula == null) {
            throw new IllegalArgumentException("Formula no encontrada");
        }

        List<Agregado> agregados = plantaId > 0 ? new AgregadoDAO().obtenerPorPlanta(plantaId) : new AgregadoDAO().obtenerTodos();
        List<Map<String, Object>> detalle = new ArrayList<>();

        BigDecimal costoMateriaPrima = BigDecimal.ZERO;
        costoMateriaPrima = costoMateriaPrima.add(calcularComponenteFormula(detalle, agregados, "ARENA", formula.getArena(), false));
        costoMateriaPrima = costoMateriaPrima.add(calcularComponenteFormula(detalle, agregados, "GRAVA", formula.getGrava(), false));
        costoMateriaPrima = costoMateriaPrima.add(calcularComponenteFormula(detalle, agregados, "CEMENTO", formula.getCemento(), false));
        costoMateriaPrima = costoMateriaPrima.add(calcularComponenteFormula(detalle, agregados, "AGUA", formula.getAgua(), true));
        costoMateriaPrima = costoMateriaPrima.add(calcularComponenteFormula(detalle, agregados, "ADITIVO1", formula.getAditivo1(), true));
        costoMateriaPrima = costoMateriaPrima.add(calcularComponenteFormula(detalle, agregados, "ADITIVO2", formula.getAditivo2(), true));
        costoMateriaPrima = costoMateriaPrima.add(calcularComponenteFormula(detalle, agregados, "ADITIVO3", formula.getAditivo3(), true));
        costoMateriaPrima = costoMateriaPrima.add(calcularComponenteFormula(detalle, agregados, "DIESEL", formula.getDiesel(), true));
        costoMateriaPrima = costoMateriaPrima.add(calcularComponenteFormulaMl(detalle, agregados, "D46", formula.getD46()));
        costoMateriaPrima = costoMateriaPrima.add(calcularComponenteFormulaMl(detalle, agregados, "B19", formula.getB19()));
        costoMateriaPrima = costoMateriaPrima.add(calcularComponenteFormula(detalle, agregados, "GRAVA_3_4", formula.getGrava34(), false));
        costoMateriaPrima = costoMateriaPrima.add(calcularComponenteFormula(detalle, agregados, "GRAVA_3_8", formula.getGrava38(), false));

        Map<String, Object> cfgPrecio = obtenerConfigPrecioFormulaActiva(plantaId);
        BigDecimal costoOperacionDefault = valorDecimalConfig(cfgPrecio, "costoOperacionM3", "142.25");
        BigDecimal costoFleteBaseM3 = valorDecimalConfig(cfgPrecio, "costoFleteM3", "144.00");
        BigDecimal margenPiso = valorDecimalConfig(cfgPrecio, "margenPiso", "0.12");
        BigDecimal margenComercial = utilidadOverride != null
                ? utilidadOverride
                : valorDecimalConfig(cfgPrecio, "margenComercial", "0.18");
        BigDecimal margenLista = valorDecimalConfig(cfgPrecio, "margenLista", "0.22");

        BigDecimal costoOperacionM3 = costoOperacionM3Override != null ? costoOperacionM3Override : costoOperacionDefault;
        BigDecimal costoKmExcedente = resolverParametroDecimal("PRECIO_VENTA_COSTO_KM_EXCEDENTE", "60", costoKmExcedenteOverride);
        BigDecimal kmIncluidos = resolverParametroDecimal("PRECIO_VENTA_KM_INCLUIDOS", "30", kmIncluidosOverride);
        BigDecimal capacidadCamionM3 = resolverParametroDecimal("PRECIO_VENTA_CAPACIDAD_CAMION_M3", "2", null);
        BigDecimal iva = resolverParametroDecimal("PRECIO_VENTA_IVA", "0.16", ivaOverride);
        BigDecimal factorZona = BigDecimal.ONE;

        if (capacidadCamionM3.compareTo(BigDecimal.ZERO) <= 0) {
            capacidadCamionM3 = new BigDecimal("2");
        }
        if (kmIncluidos.compareTo(BigDecimal.ZERO) < 0) {
            kmIncluidos = BigDecimal.ZERO;
        }
        int viajesCalculados = volumen.divide(capacidadCamionM3, 0, RoundingMode.CEILING).intValue();
        int viajes = (viajesOverride != null && viajesOverride > 0) ? viajesOverride : (viajesCalculados <= 0 ? 1 : viajesCalculados);
        BigDecimal kmExcedente = distancia.subtract(kmIncluidos);
        if (kmExcedente.compareTo(BigDecimal.ZERO) < 0) {
            kmExcedente = BigDecimal.ZERO;
        }

        BigDecimal costoFleteExcedenteTotal = kmExcedente.multiply(costoKmExcedente).multiply(BigDecimal.valueOf(viajes));
        BigDecimal costoFleteExcedenteM3 = volumen.compareTo(BigDecimal.ZERO) > 0
                ? costoFleteExcedenteTotal.divide(volumen, 6, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        BigDecimal costoFlete = costoFleteBaseM3.add(costoFleteExcedenteM3);
        BigDecimal costoConcreto = costoMateriaPrima.add(costoOperacionM3).add(costoFlete);

        BigDecimal precioPisoSinIvaM3 = costoConcreto.multiply(BigDecimal.ONE.add(margenPiso));
        BigDecimal utilidadPisoM3 = precioPisoSinIvaM3.subtract(costoConcreto);
        BigDecimal precioComercialSinIvaM3 = costoConcreto.multiply(BigDecimal.ONE.add(margenComercial));
        BigDecimal utilidadComercialM3 = precioComercialSinIvaM3.subtract(costoConcreto);
        BigDecimal precioListaSinIvaM3 = costoConcreto.multiply(BigDecimal.ONE.add(margenLista));
        BigDecimal utilidadListaM3 = precioListaSinIvaM3.subtract(costoConcreto);

        BigDecimal precioBaseSinIvaM3 = precioComercialSinIvaM3;
        BigDecimal precioBaseConIvaM3 = precioBaseSinIvaM3.multiply(BigDecimal.ONE.add(iva));
        BigDecimal precioZonaSinIvaM3 = precioBaseSinIvaM3.multiply(factorZona);
        BigDecimal precioZonaConIvaM3 = precioZonaSinIvaM3.multiply(BigDecimal.ONE.add(iva));
        BigDecimal precioSinIvaM3 = precioZonaSinIvaM3;
        BigDecimal precioConIvaM3 = precioZonaConIvaM3;
        BigDecimal totalVenta = precioConIvaM3.multiply(volumen);

        Map<String, Object> out = new HashMap<>();
        out.put("formulaId", formulaId);
        out.put("nombreFormula", formula.getNombreFormula());
        out.put("volumenM3", volumen);
        out.put("distanciaKm", distancia);
        out.put("zonaComercial", zonaComercial == null ? "" : zonaComercial);
        out.put("costoMateriaPrima", costoMateriaPrima);
        out.put("costoProduccion", costoOperacionM3.setScale(2, RoundingMode.HALF_UP));
        out.put("kmIncluidos", kmIncluidos);
        out.put("kmExcedente", kmExcedente);
        out.put("costoKmExcedente", costoKmExcedente);
        out.put("viajes", viajes);
        out.put("costoFleteBaseM3", costoFleteBaseM3);
        out.put("costoFleteExcedenteTotal", costoFleteExcedenteTotal);
        out.put("costoFleteExcedenteM3", costoFleteExcedenteM3);
        out.put("costoFlete", costoFlete);
        out.put("costoConcreto", costoConcreto);
        out.put("precioDiesel", BigDecimal.ZERO);
        out.put("capacidadCamionM3", capacidadCamionM3);
        out.put("rendimientoKmLitro", BigDecimal.ZERO);
        out.put("margenPiso", margenPiso);
        out.put("precioPisoSinIvaM3", precioPisoSinIvaM3);
        out.put("utilidadPisoM3", utilidadPisoM3);
        out.put("margenComercial", margenComercial);
        out.put("precioComercialSinIvaM3", precioComercialSinIvaM3);
        out.put("utilidadComercialM3", utilidadComercialM3);
        out.put("margenLista", margenLista);
        out.put("precioListaSinIvaM3", precioListaSinIvaM3);
        out.put("utilidadListaM3", utilidadListaM3);
        out.put("utilidad", margenComercial);
        out.put("iva", iva);
        out.put("factorZona", factorZona);
        out.put("precioBaseSinIvaM3", precioBaseSinIvaM3);
        out.put("precioBaseConIvaM3", precioBaseConIvaM3);
        out.put("precioZonaSinIvaM3", precioZonaSinIvaM3);
        out.put("precioZonaConIvaM3", precioZonaConIvaM3);
        out.put("precioSinIvaM3", precioSinIvaM3);
        out.put("precioConIvaM3", precioConIvaM3);
        out.put("precioVentaM3", precioConIvaM3);
        out.put("costoM3", costoConcreto);
        out.put("totalVenta", totalVenta);
        out.put("configuracionPrecioId", cfgPrecio.get("id"));
        out.put("detalle", detalle);
        return out;
    }

    private BigDecimal calcularComponenteFormula(List<Map<String, Object>> detalle,
                                                 List<Agregado> inventario,
                                                 String materialTipoObjetivo,
                                                 BigDecimal cantidadFormula,
                                                 boolean liquido) {
        BigDecimal cantidadBase = cantidadFormula != null ? cantidadFormula : BigDecimal.ZERO;
        if (cantidadBase.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        Agregado encontrado = buscarAgregadoPorTipo(inventario, materialTipoObjetivo);
        if (encontrado == null || encontrado.getPrecioUnitario() == null) {
            return BigDecimal.ZERO;
        }
        String unidad = encontrado.getUnidadMedida() != null ? encontrado.getUnidadMedida().trim().toLowerCase() : "";
        BigDecimal cantidadNormalizada = normalizarCantidadFormula(cantidadBase, unidad, liquido);
        BigDecimal precio = encontrado.getPrecioUnitario();
        BigDecimal subtotal = cantidadNormalizada.multiply(precio);

        Map<String, Object> row = new HashMap<>();
        row.put("materialTipo", materialTipoObjetivo);
        row.put("cantidadBase", cantidadBase);
        row.put("cantidadNormalizada", cantidadNormalizada);
        row.put("unidadInventario", unidad);
        row.put("precioUnitario", precio);
        row.put("subtotal", subtotal);
        detalle.add(row);
        return subtotal;
    }

    private BigDecimal calcularComponenteFormulaMl(List<Map<String, Object>> detalle,
                                                   List<Agregado> inventario,
                                                   String materialTipoObjetivo,
                                                   BigDecimal cantidadFormulaMl) {
        BigDecimal cantidadBaseMl = cantidadFormulaMl != null ? cantidadFormulaMl : BigDecimal.ZERO;
        if (cantidadBaseMl.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        Agregado encontrado = buscarAgregadoPorTipo(inventario, materialTipoObjetivo);
        if (encontrado == null || encontrado.getPrecioUnitario() == null) {
            return BigDecimal.ZERO;
        }
        String unidad = encontrado.getUnidadMedida() != null ? encontrado.getUnidadMedida().trim().toLowerCase() : "";
        BigDecimal cantidadNormalizada;
        if (unidad.contains("ml") || unidad.contains("mililit")) {
            cantidadNormalizada = cantidadBaseMl;
        } else if (unidad.equals("l") || unidad.equals("lt") || unidad.equals("lts") || unidad.contains("litro")) {
            cantidadNormalizada = cantidadBaseMl.divide(new BigDecimal("1000"), 6, java.math.RoundingMode.HALF_UP);
        } else {
            cantidadNormalizada = cantidadBaseMl;
        }
        BigDecimal precio = encontrado.getPrecioUnitario();
        BigDecimal subtotal = cantidadNormalizada.multiply(precio);

        Map<String, Object> row = new HashMap<>();
        row.put("materialTipo", materialTipoObjetivo);
        row.put("cantidadBase", cantidadBaseMl);
        row.put("cantidadNormalizada", cantidadNormalizada);
        row.put("unidadInventario", unidad);
        row.put("precioUnitario", precio);
        row.put("subtotal", subtotal);
        detalle.add(row);
        return subtotal;
    }

    private BigDecimal normalizarCantidadFormula(BigDecimal cantidadBase, String unidadInventario, boolean liquido) {
        if (unidadInventario == null) {
            return cantidadBase;
        }
        String u = unidadInventario.trim().toLowerCase();
        if (liquido) {
            if (u.contains("ml") || u.contains("mililit")) {
                return cantidadBase.multiply(new BigDecimal("1000"));
            }
            if (u.equals("l") || u.equals("lt") || u.equals("lts") || u.contains("litro")) {
                return cantidadBase;
            }
            if (u.equals("m3") || u.contains("metro cubico")) {
                return cantidadBase.divide(new BigDecimal("1000"), 6, java.math.RoundingMode.HALF_UP);
            }
            if (u.contains("gal")) {
                return cantidadBase.divide(new BigDecimal("3.78541"), 6, java.math.RoundingMode.HALF_UP);
            }
        } else {
            if (u.equals("g") || u.contains("gram")) {
                return cantidadBase.multiply(new BigDecimal("1000"));
            }
            if (u.equals("kg") || u.contains("kilo")) {
                return cantidadBase;
            }
            if (u.contains("ton")) {
                return cantidadBase.divide(new BigDecimal("1000"), 6, java.math.RoundingMode.HALF_UP);
            }
            if (u.equals("lb") || u.contains("libra")) {
                return cantidadBase.multiply(new BigDecimal("2.20462262"));
            }
        }
        return cantidadBase;
    }

    private Agregado buscarAgregadoPorTipo(List<Agregado> inventario, String materialTipoObjetivo) {
        if (inventario == null || inventario.isEmpty()) {
            return null;
        }
        String target = materialTipoObjetivo == null ? "" : materialTipoObjetivo.trim().toUpperCase();
        String targetNorm = normalizarMaterialKey(target);
        for (Agregado a : inventario) {
            String tipo = a.getMaterialTipo() != null ? a.getMaterialTipo().trim().toUpperCase() : "";
            if (target.equals(tipo) || normalizarMaterialKey(tipo).equals(targetNorm)) {
                return a;
            }
        }
        if (target.startsWith("ADITIVO")) {
            for (Agregado a : inventario) {
                String tipo = a.getMaterialTipo() != null ? a.getMaterialTipo().trim().toUpperCase() : "";
                if (tipo.startsWith("ADITIVO")) {
                    return a;
                }
            }
        }
        for (Agregado a : inventario) {
            String tipo = a.getMaterialTipo() != null ? a.getMaterialTipo().trim().toUpperCase() : "";
            if (tipo.contains(target)) {
                return a;
            }
        }
        return null;
    }

    private String normalizarMaterialKey(String txt) {
        if (txt == null) return "";
        return txt.toUpperCase().replace(" ", "").replace("_", "").replace("/", "").replace("-", "");
    }

    private Map<String, Object> obtenerConfigPrecioFormulaActiva(int plantaId) {
        return precioFormulaConfigDAO.obtenerConfiguracionActiva(plantaId > 0 ? Integer.valueOf(plantaId) : null);
    }

    private BigDecimal valorDecimalConfig(Map<String, Object> config, String key, String def) {
        if (config != null) {
            Object raw = config.get(key);
            if (raw instanceof BigDecimal) {
                return (BigDecimal) raw;
            }
            if (raw != null) {
                try {
                    return new BigDecimal(String.valueOf(raw).trim());
                } catch (Exception ignore) {
                }
            }
        }
        return new BigDecimal(def);
    }

    private BigDecimal resolverParametroDecimal(String key, String def, BigDecimal overrideValue) {
        if (overrideValue != null) {
            return overrideValue;
        }
        String raw = leerConfigLocal(key, def);
        try {
            return new BigDecimal(raw.trim());
        } catch (Exception ex) {
            return new BigDecimal(def);
        }
    }

    private BigDecimal resolverUtilidadVenta(String zonaComercial, BigDecimal utilidadOverride) {
        if (utilidadOverride != null) {
            return utilidadOverride;
        }
        return resolverParametroDecimal("PRECIO_VENTA_UTILIDAD", "0.18", null);
    }

    private BigDecimal resolverFactorZona(String zonaComercial, BigDecimal factorZonaOverride) {
        if (factorZonaOverride != null && factorZonaOverride.compareTo(BigDecimal.ZERO) > 0) {
            return factorZonaOverride;
        }
        String zonaNorm = normalizarMaterialKey(zonaComercial);
        if (!zonaNorm.isEmpty()) {
            String cfgKey = "PRECIO_VENTA_FACTOR_ZONA_" + zonaNorm;
            String cfgVal = leerConfigLocal(cfgKey, "");
            if (cfgVal != null && !cfgVal.trim().isEmpty()) {
                try {
                    return new BigDecimal(cfgVal.trim());
                } catch (Exception ignore) {
                }
            }
        }
        if ("FORANEA".equals(zonaNorm) || "FORANEO".equals(zonaNorm)) {
            return new BigDecimal("1.08");
        }
        if ("INDUSTRIAL".equals(zonaNorm)) {
            return new BigDecimal("1.05");
        }
        if ("RESIDENCIAL".equals(zonaNorm)) {
            return new BigDecimal("1.03");
        }
        return BigDecimal.ONE;
    }

    private void agregarLogoPDF(Document doc, HttpSession session) {
        try {
            ServletContext sc = session.getServletContext();
            String logoPath = sc.getRealPath("/resources/logo.png");
            if (logoPath == null) return;
            Image logo = Image.getInstance(logoPath);
            logo.scaleToFit(130, 65);
            logo.setAlignment(Image.ALIGN_LEFT);
            logo.setSpacingAfter(4f);
            doc.add(logo);
        } catch (Exception ignore) {
        }
    }

    @GetMapping("/comprador/ordenes_compra")
    public String listarOrdenesCompra(Model model, HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "COMPRADOR")) {
            return "redirect:/";
        }

        return "redirect:/app?m=comprador_ordenes";
    }

    @PostMapping("/comprador/ordenes_compra/guardar")
    public String guardarOrdenCompra(@RequestParam("proveedorId") int proveedorId,
            @RequestParam("materialId") int materialId,
            @RequestParam("cantidad") int cantidad,
            @RequestParam("fechaOrden") String fechaOrdenStr,
            HttpSession session) throws SQLException, ParseException {
        if (!validarSesionYRol(session, "COMPRADOR")) {
            return "redirect:/";
        }

        OrdenCompra orden = new OrdenCompra();
        orden.setProveedorId(proveedorId);
        orden.setMaterialId(materialId);
        orden.setCantidad(cantidad);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        orden.setFechaOrden(sdf.parse(fechaOrdenStr));
        orden.setEstado("PENDIENTE");

        ordenCompraDAO.insertar(orden);
        return "redirect:/app?m=comprador_ordenes";
    }

    @GetMapping("/comprador/ordenes_compra/actualizarEstado")
    public String actualizarEstadoOrden(@RequestParam("id") int id,
            @RequestParam("estado") String estado,
            HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "COMPRADOR")) {
            return "redirect:/";
        }

        OrdenCompra orden = ordenCompraDAO.obtenerPorId(id);
        if (orden != null) {
            orden.setEstado(estado);
            ordenCompraDAO.actualizar(orden);
        }

        return "redirect:/app?m=comprador_ordenes";
    }

    @GetMapping("/comprador/ordenes_compra/eliminar")
    public String eliminarOrdenCompra(@RequestParam("id") int id, HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "COMPRADOR")) {
            return "redirect:/";
        }

        ordenCompraDAO.eliminar(id);
        return "redirect:/app?m=comprador_ordenes";
    }

    /**
     * RECEPCIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN DE ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œRDENES GestiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n de recepciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n de mercancÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â­as y actualizaciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n
     * de inventarios
     */
    @GetMapping("/comprador/recepcion_ordenes")
    public String listarOrdenesRecepcion(Model model, HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "COMPRADOR")) {
            return "redirect:/";
        }

        return "redirect:/app?m=comprador_recepcion";
    }

    @PostMapping("/comprador/recepcion_ordenes/marcarPendiente")
    public String marcarPendienteRecibo(@RequestParam("id") int id, HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "COMPRADOR")) {
            return "redirect:/";
        }
        ordenCompraDAO.actualizarEstado(id, "PENDIENTE DE RECIBO");
        return "redirect:/app?m=comprador_recepcion";
    }

    @PostMapping("/comprador/recepcion_ordenes/registrarRecibo")
    public String registrarRecibo(@RequestParam("id") int id,
            @RequestParam("plantaId") int plantaId,
            HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "COMPRADOR")) {
            return "redirect:/";
        }

        int plantaSesion = obtenerPlantaSesion(session);
        int plantaAplicada = plantaSesion > 0 ? plantaSesion : plantaId;
        OrdenCompra orden = ordenCompraDAO.obtenerPorId(id);
        if (orden != null && "PENDIENTE DE RECIBO".equalsIgnoreCase(orden.getEstado())) {
            ordenCompraDAO.actualizarEstado(id, "RECIBIDO");

            String tipo = determinarTipoMaterial(orden.getMaterialId());
            inventarioDAO.agregarStock(plantaAplicada, orden.getMaterialId(), orden.getCantidad(), tipo);
        }
        return "redirect:/app?m=comprador_recepcion";
    }

    /**
     * Determina el tipo de material (DIRECTO o INDIRECTO) segÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Âºn su ID
     */
    private String determinarTipoMaterial(int materialId) {
        List<Integer> directos = Arrays.asList(1, 2, 3, 4, 5, 6);
        return directos.contains(materialId) ? "DIRECTO" : "INDIRECTO";
    }

    /**
     * GESTIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN DE INVENTARIOS EN COMPRAS Control de inventarios desde el ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡rea de
     * compras
     */
    @GetMapping("/comprador/inventarios")
    public String mostrarInventarioComprador(Model model, HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "COMPRADOR")) {
            return "redirect:/";
        }

        return "redirect:/app?m=comprador_inventario";
    }

    /**
     * CONSUMO DE INVENTARIO Registro y seguimiento del consumo de materiales
     */
    @GetMapping("/comprador/consumo_inventario")
    public String mostrarFormularioConsumoInventario(Model model, HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "COMPRADOR")) {
            return "redirect:/";
        }
        return "redirect:/app?m=comprador_consumo";
    }

    @GetMapping("/api/comprador/ordenes")
    @ResponseBody
    public ResponseEntity<?> apiCompradorOrdenes(HttpSession session) {
        if (!validarSesionYRol(session, "COMPRADOR")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            List<OrdenCompra> ordenes = ordenCompraDAO.listarTodas();
            List<Proveedor> proveedores = proveedorDAO.listarTodos();
            List<Material> materiales = materialDAO.listarTodos();

            Map<Integer, String> provNombre = new HashMap<>();
            for (Proveedor p : proveedores) {
                provNombre.put(p.getId(), p.getNombre());
            }
            Map<Integer, String> matNombre = new HashMap<>();
            for (Material m : materiales) {
                matNombre.put(m.getId(), m.getNombre());
            }

            List<Map<String, Object>> ordenesMap = new ArrayList<>();
            for (OrdenCompra o : ordenes) {
                Map<String, Object> row = new HashMap<>();
                row.put("id", o.getId());
                row.put("proveedorId", o.getProveedorId());
                row.put("proveedorNombre", provNombre.getOrDefault(o.getProveedorId(), "N/A"));
                row.put("materialId", o.getMaterialId());
                row.put("materialNombre", matNombre.getOrDefault(o.getMaterialId(), "N/A"));
                row.put("cantidad", o.getCantidad());
                row.put("fechaOrden", o.getFechaOrden() != null ? o.getFechaOrden().toString() : "");
                row.put("estado", o.getEstado());
                ordenesMap.add(row);
            }

            List<Map<String, Object>> provMap = new ArrayList<>();
            for (Proveedor p : proveedores) {
                Map<String, Object> row = new HashMap<>();
                row.put("id", p.getId());
                row.put("nombre", p.getNombre());
                provMap.add(row);
            }

            List<Map<String, Object>> matMap = new ArrayList<>();
            for (Material m : materiales) {
                Map<String, Object> row = new HashMap<>();
                row.put("id", m.getId());
                row.put("nombre", m.getNombre());
                matMap.add(row);
            }

            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("ordenes", ordenesMap);
            out.put("proveedores", provMap);
            out.put("materiales", matMap);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @PostMapping("/api/comprador/ordenes")
    @ResponseBody
    public ResponseEntity<?> apiCrearOrdenComprador(@RequestBody Map<String, Object> payload, HttpSession session) {
        if (!validarSesionYRol(session, "COMPRADOR")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            OrdenCompra orden = new OrdenCompra();
            orden.setProveedorId(convertirDatoEntero(payload.get("proveedorId")));
            orden.setMaterialId(convertirDatoEntero(payload.get("materialId")));
            orden.setCantidad(convertirDatoEntero(payload.get("cantidad")));
            orden.setFechaOrden(new SimpleDateFormat("yyyy-MM-dd").parse(String.valueOf(payload.get("fechaOrden"))));
            orden.setEstado("PENDIENTE");
            boolean ok = ordenCompraDAO.insertar(orden);
            return ResponseEntity.ok(Collections.singletonMap("success", ok));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @DeleteMapping("/api/comprador/ordenes/{id}")
    @ResponseBody
    public ResponseEntity<?> apiEliminarOrdenComprador(@PathVariable("id") int id, HttpSession session) {
        if (!validarSesionYRol(session, "COMPRADOR")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            boolean ok = ordenCompraDAO.eliminar(id);
            return ResponseEntity.ok(Collections.singletonMap("success", ok));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/comprador/recepcion")
    @ResponseBody
    public ResponseEntity<?> apiRecepcionComprador(HttpSession session) {
        if (!validarSesionYRol(session, "COMPRADOR")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            List<String> estados = Arrays.asList("PAGADA", "PENDIENTE DE RECIBO");
            List<OrdenCompra> ordenes = ordenCompraDAO.listarPorEstados(estados);
            List<Proveedor> proveedores = proveedorDAO.listarTodos();
            List<Material> materiales = materialDAO.listarTodos();
            Map<Integer, String> provNombre = new HashMap<>();
            for (Proveedor p : proveedores) {
                provNombre.put(p.getId(), p.getNombre());
            }
            Map<Integer, String> matNombre = new HashMap<>();
            for (Material m : materiales) {
                matNombre.put(m.getId(), m.getNombre());
            }

            List<Map<String, Object>> rows = new ArrayList<>();
            for (OrdenCompra o : ordenes) {
                Map<String, Object> row = new HashMap<>();
                row.put("id", o.getId());
                row.put("proveedorNombre", provNombre.getOrDefault(o.getProveedorId(), "N/A"));
                row.put("materialNombre", matNombre.getOrDefault(o.getMaterialId(), "N/A"));
                row.put("cantidad", o.getCantidad());
                row.put("fechaOrden", o.getFechaOrden() != null ? o.getFechaOrden().toString() : "");
                row.put("estado", o.getEstado());
                rows.add(row);
            }
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("plantaSesion", obtenerPlantaSesion(session));
            out.put("ordenes", rows);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @PostMapping("/api/comprador/recepcion/{id}/marcar-pendiente")
    @ResponseBody
    public ResponseEntity<?> apiMarcarPendienteComprador(@PathVariable("id") int id, HttpSession session) {
        if (!validarSesionYRol(session, "COMPRADOR")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            boolean ok = ordenCompraDAO.actualizarEstado(id, "PENDIENTE DE RECIBO");
            return ResponseEntity.ok(Collections.singletonMap("success", ok));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @PostMapping("/api/comprador/recepcion/{id}/registrar-recibo")
    @ResponseBody
    public ResponseEntity<?> apiRegistrarReciboComprador(@PathVariable("id") int id,
            @RequestBody(required = false) Map<String, Object> payload,
            HttpSession session) {
        if (!validarSesionYRol(session, "COMPRADOR")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int plantaSesion = obtenerPlantaSesion(session);
            int plantaId = plantaSesion > 0 ? plantaSesion : Integer.parseInt(String.valueOf(payload.get("plantaId")));
            OrdenCompra orden = ordenCompraDAO.obtenerPorId(id);
            if (orden != null && "PENDIENTE DE RECIBO".equalsIgnoreCase(orden.getEstado())) {
                ordenCompraDAO.actualizarEstado(id, "RECIBIDO");
                String tipo = determinarTipoMaterial(orden.getMaterialId());
                inventarioDAO.agregarStock(plantaId, orden.getMaterialId(), orden.getCantidad(), tipo);
            }
            return ResponseEntity.ok(Collections.singletonMap("success", true));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/comprador/inventarios")
    @ResponseBody
    public ResponseEntity<?> apiInventariosComprador(HttpSession session) {
        if (!validarSesionYRol(session, "COMPRADOR")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int plantaId = obtenerPlantaSesion(session);
            List<Inventario> inventarios = plantaId > 0 ? inventarioDAO.listarPorPlanta(plantaId) : inventarioDAO.listar();
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("inventarios", inventarios);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/comprador/consumos")
    @ResponseBody
    public ResponseEntity<?> apiConsumosComprador(HttpSession session) {
        if (!validarSesionYRol(session, "COMPRADOR")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int plantaSesion = obtenerPlantaSesion(session);
            List<Concreteras> plantas = concreterasDAO.listarConcreteras();
            if (plantaSesion > 0) {
                plantas.removeIf(p -> p.getId() != plantaSesion);
            }
            List<Material> materiales = materialDAO.listarTodos();
            ConsumoInventarioDAO consumoDAO = new ConsumoInventarioDAO();
            List<ConsumoInventario> consumos = plantaSesion > 0 ? consumoDAO.obtenerPorPlanta(plantaSesion) : consumoDAO.obtenerTodos();

            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("plantas", plantas);
            out.put("materiales", materiales);
            out.put("consumos", consumos);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @PostMapping("/api/comprador/consumos")
    @ResponseBody
    public ResponseEntity<?> apiRegistrarConsumoComprador(@RequestBody Map<String, Object> payload, HttpSession session) {
        if (!validarSesionYRol(session, "COMPRADOR")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int plantaSesion = obtenerPlantaSesion(session);
            int plantaId = plantaSesion > 0 ? plantaSesion : Integer.parseInt(String.valueOf(payload.get("plantaId")));
            int materialId = Integer.parseInt(String.valueOf(payload.get("materialId")));
            double cantidad = Double.parseDouble(String.valueOf(payload.get("cantidad")));
            String motivo = String.valueOf(payload.get("motivo"));
            LocalDate fecha = LocalDate.parse(String.valueOf(payload.get("fechaConsumo")));
            Usuario usuario = (Usuario) session.getAttribute("usuario");

            ConsumoInventario consumo = new ConsumoInventario();
            consumo.setPlantaId(plantaId);
            consumo.setMaterialId(materialId);
            consumo.setCantidad(cantidad);
            consumo.setMotivo(motivo);
            consumo.setFechaConsumo(fecha);
            consumo.setRegistradoPor(usuario != null ? usuario.getNombreCompleto() : "Sistema");

            ConsumoInventarioDAO dao = new ConsumoInventarioDAO();
            boolean ok = dao.registrarConsumo(consumo);
            if (ok) {
                InventarioDAO.reducirStock(plantaId, materialId, cantidad);
            }
            return ResponseEntity.ok(Collections.singletonMap("success", ok));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }
    @PostMapping("/comprador/consumo_inventario/registrar")
    public String registrarConsumoInventario(HttpServletRequest request, RedirectAttributes redirect, HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "COMPRADOR")) {
            return "redirect:/";
        }
        int plantaSesion = obtenerPlantaSesion(session);
        int plantaId = plantaSesion > 0 ? plantaSesion : Integer.parseInt(request.getParameter("planta_id"));
        int materialId = Integer.parseInt(request.getParameter("material_id"));
        double cantidad = Double.parseDouble(request.getParameter("cantidad"));
        String motivo = request.getParameter("motivo");
        String fecha = request.getParameter("fecha_consumo");
        String registradoPor = request.getParameter("registrado_por");

        ConsumoInventario consumo = new ConsumoInventario();
        consumo.setPlantaId(plantaId);
        consumo.setMaterialId(materialId);
        consumo.setCantidad(cantidad);
        consumo.setMotivo(motivo);
        consumo.setFechaConsumo(LocalDate.parse(fecha));
        consumo.setRegistradoPor(registradoPor);

        ConsumoInventarioDAO dao = new ConsumoInventarioDAO();
        boolean exito = dao.registrarConsumo(consumo);
        if (exito) {
            InventarioDAO.reducirStock(plantaId, materialId, cantidad);
            redirect.addFlashAttribute("mensaje", "Consumo registrado correctamente.");
        } else {
            redirect.addFlashAttribute("error", "Error al registrar el consumo.");
        }
        return "redirect:/app?m=comprador_consumo";
    }

    // ==================== MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œDULO DE GERENCIA DE PRODUCCIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN ====================
    /**
     * CONTROLADORES DE GERENCIA DE PRODUCCIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN Funciones: - Dashboard de
     * producciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n con mÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©tricas - GestiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n de remisiones y entregas - Control de
     * inventarios de producciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n - Seguimiento de ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³rdenes de producciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n
     */
    /**
     * Dashboard principal de gerencia de producciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n Muestra mÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©tricas de
     * producciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n y control operativo
     */
    /**
     *
     * MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³dulo de DosificaciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n - Rol GERENTE
     *
     */
@GetMapping("/gerente/dosificacion")
public String mostrarDosificacion(Model model, HttpSession session) {
    Usuario user = (Usuario) session.getAttribute("usuario");
    if (user == null || !validarSesionYRol(session, "CONTADURIA,GERENTE_PRODUCCION,GERENTE")) {
        return "redirect:/";
    }

    AgregadoDAO dao = new AgregadoDAO();
    // FILTRADO POR PLANTA DEL USUARIO
    List<Agregado> lista = dao.obtenerPorPlanta(user.getPlantaId());
    
    model.addAttribute("listaAgregados", lista);
    return "redirect:/app?m=gerente_dosificacion";
}

@PostMapping("/gerente/dosificacion/insertar")
@ResponseBody
public Map<String, Object> insertarAgregado(HttpServletRequest request, HttpSession session) {
    Map<String, Object> resp = new HashMap<>();
    Usuario user = (Usuario) session.getAttribute("usuario");
    
    try {
        Agregado a = new Agregado();
        a.setMaterialTipo(request.getParameter("material_tipo"));
        a.setNombreEspecifico(request.getParameter("nombre_especifico"));
        a.setCantidad(new BigDecimal(request.getParameter("cantidad")));
        a.setPrecioUnitario(new BigDecimal(request.getParameter("precio_unitario")));
        a.setUnidadMedida(request.getParameter("unidad_medida"));
        a.setPlantaId(user.getPlantaId()); // ASIGNACIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN AUTOMÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚ÂTICA DE PLANTA

        boolean exito = new AgregadoDAO().insertar(a);
        resp.put("success", exito);
        resp.put("message", exito ? "Material agregado" : "Error al insertar");
    } catch (Exception e) {
        resp.put("success", false);
        resp.put("message", e.getMessage());
    }
    return resp;
}

@PostMapping("/gerente/dosificacion/restar")
@ResponseBody
public Map<String, Object> restarAgregado(HttpServletRequest request, HttpSession session) {
    Map<String, Object> resp = new HashMap<>();
    Usuario user = (Usuario) session.getAttribute("usuario");
    try {
        int id = Integer.parseInt(request.getParameter("id"));
        BigDecimal restar = new BigDecimal(request.getParameter("cantidadARestar"));
        
        boolean exito = new AgregadoDAO().restarCantidad(id, restar, user.getPlantaId());
        resp.put("success", exito);
        resp.put("message", exito ? "Stock actualizado" : "Error: Stock insuficiente o registro no encontrado");
    } catch (Exception e) {
        resp.put("success", false);
        resp.put("message", e.getMessage());
    }
    return resp;
}

@PostMapping("/gerente/dosificacion/eliminar")
@ResponseBody
public Map<String, Object> eliminarAgregado(HttpServletRequest request, HttpSession session) {
    Map<String, Object> resp = new HashMap<>();
    Usuario user = (Usuario) session.getAttribute("usuario");
    try {
        int id = Integer.parseInt(request.getParameter("id"));
        boolean exito = new AgregadoDAO().eliminar(id, user.getPlantaId());
        resp.put("success", exito);
        resp.put("message", exito ? "Registro eliminado" : "Error al eliminar");
    } catch (Exception e) {
        resp.put("success", false);
        resp.put("message", e.getMessage());
    }
    return resp;
}

    @GetMapping("/gerente/dashboard")
    public String mostrarDashboardgerente(HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,GERENTE_PRODUCCION,GERENTE")) {
            return "redirect:/";
        }
        return "redirect:/app?m=gerente_dashboard";
    }

    /**
     * GESTIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN DE REMISIONES CreaciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n y seguimiento de remisiones de productos
     */
    @GetMapping("/gerente/remisiones")
    public String mostrarFormularioRemisiones(Model model, HttpSession session) throws SQLException {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/login";
        }

        // Cargar datos necesarios para el formulario
        ClienteDAO clienteDAO = new ClienteDAO();
        List<Cliente> listaClientes = clienteDAO.obtenerTodos();
        model.addAttribute("listaClientes", listaClientes);

        int plantaUsuario = obtenerPlantaSesion(session);
        List<Inventario> listaProductos = plantaUsuario > 0
                ? inventarioDAO.listarPorPlanta(plantaUsuario)
                : inventarioDAO.listar();
        model.addAttribute("listaProductos", listaProductos);

        FrentesDAO frenteDAO = new FrentesDAO();
        List<Frente> listaFrentes = frenteDAO.obtenerTodos();
        model.addAttribute("listaFrentes", listaFrentes);

        NotaVentaDAO notaVentaDAO = new NotaVentaDAO();
        List<NotaVenta> listaNotasVentas = filtrarNotasPorPlanta(notaVentaDAO.listar(), plantaUsuario);
        model.addAttribute("listaNotasVentas", listaNotasVentas);

        TransportistaDAO transportistaDAO = new TransportistaDAO();
        List<Transportista> listaTransportistas = transportistaDAO.obtenerTodos();
        model.addAttribute("listaTransportistas", listaTransportistas);

        RemisionDAO remisionDAO = new RemisionDAO();
        List<Remision> listaRemisiones = filtrarRemisionesPorPlanta(remisionDAO.obtenerTodos(), plantaUsuario);
        model.addAttribute("listaRemisiones", listaRemisiones);

        return "redirect:/app?m=gerente_remisiones";
    }

    @PostMapping("/gerente/remisiones")
    @ResponseBody
    public Map<String, Object> guardarRemision(HttpServletRequest request, HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        try {
            // Obtener y validar parÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡metros
            String folio = request.getParameter("folio");
            String fechaRemision = request.getParameter("fechaRemision");
            String clienteIdStr = request.getParameter("clienteId");
            String transportistaStr = request.getParameter("transportista");
            String frenteStr = request.getParameter("frente");
            String numContrato = request.getParameter("num_contrato");
            String destino = request.getParameter("destino");
            String tipoContratacion = request.getParameter("tipo_contratacion");
            String observaciones = request.getParameter("observaciones");
            String notaVentaIdStr = request.getParameter("notaVentaId");
            String producto = request.getParameter("producto");
            String cantidadStr = request.getParameter("cantidad");

            // Validaciones
            if (folio == null || folio.trim().isEmpty()) {
                response.put("success", false);
                response.put("mensaje", "El folio es requerido");
                return response;
            }

            if (producto == null || producto.trim().isEmpty()) {
                response.put("success", false);
                response.put("mensaje", "El producto es requerido");
                return response;
            }

            if (cantidadStr == null || cantidadStr.trim().isEmpty()) {
                response.put("success", false);
                response.put("mensaje", "La cantidad es requerida");
                return response;
            }

            // Conversiones con manejo de errores
            double cantidad;
            try {
                cantidad = Double.parseDouble(cantidadStr);
            } catch (NumberFormatException e) {
                response.put("success", false);
                response.put("mensaje", "Cantidad invÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡lida");
                return response;
            }

            int clienteId = Integer.parseInt(clienteIdStr.trim());
            int transportista = Integer.parseInt(transportistaStr.trim());
            int frente = Integer.parseInt(frenteStr.trim());
            int notaVentaId = Integer.parseInt(notaVentaIdStr.trim());
            int plantaSesion = obtenerPlantaSesion(session);

            Usuario usuario = (Usuario) session.getAttribute("usuario");
            if (usuario == null) {
                response.put("success", false);
                response.put("mensaje", "SesiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n expirada");
                return response;
            }

            // Insertar remisiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n
            NotaVenta notaVenta = obtenerNotaVentaEnPlanta(notaVentaId, plantaSesion);
            if (notaVenta == null) {
                response.put("success", false);
                response.put("mensaje", "La nota de venta no pertenece a tu planta");
                return response;
            }

            int remisionId = remisionDAO.insertarRemision(
                    folio.trim(),
                    notaVentaId,
                    clienteId,
                    transportista,
                    frente,
                    numContrato != null ? numContrato.trim() : null,
                    destino != null ? destino.trim() : null,
                    tipoContratacion != null ? tipoContratacion.trim() : null,
                    observaciones != null ? observaciones.trim() : null,
                    producto.trim(),
                    cantidad,
                    usuario.getId());

            response.put("success", true);
            response.put("mensaje", "RemisiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n guardada exitosamente");
            response.put("remisionId", remisionId);
            return response;

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("mensaje", "Error: " + e.getMessage());
            return response;
        }
    }

    @GetMapping("/gerente/personal")
    public String mostrarPersonalGerente(Model model, HttpSession session) throws SQLException {
        Usuario usuario = (Usuario) session.getAttribute("usuario");

        // Verifica sesiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n y rol
        if (usuario == null || !("GERENTE_PRODUCCION".equals(usuario.getRol()) || "GERENTE".equals(usuario.getRol()))) {
            return "redirect:/";
        }

        PersonalDAO personalDAO = new PersonalDAO();
        List<Personal> listaPersonal;

        // Obtiene el personal filtrado por la planta del gerente
        listaPersonal = personalDAO.listarPorPlantaDelGerente(usuario.getId());

        model.addAttribute("listaPersonal", listaPersonal);
        return "redirect:/app?m=gerente_personal";
    }

    /**
     * Muestra la vista de personal para gerente filtrado por su planta
     */
    /**
     * Agregar nuevo registro de personal
     */
    @PostMapping("/gerente/personal/agregar")
    @ResponseBody
    public Map<String, Object> agregarPersonalGerente(@RequestBody Personal personal, HttpSession session) {
        Map<String, Object> responseGerente = new HashMap<>();
        try {
            if (!validarSesionYRolGerente(session, "GERENTE")) {
                responseGerente.put("success", false);
                responseGerente.put("message", "No autorizado");
                return responseGerente;
            }

            int plantaSesion = obtenerPlantaSesion(session);
            if (plantaSesion > 0) {
                personal.setPlanta(String.valueOf(plantaSesion));
            }
            boolean insertadoGerente = new PersonalDAO().insertar(personal);
            responseGerente.put("success", insertadoGerente);
            responseGerente.put("message", insertadoGerente ? "Registro agregado correctamente" : "Error al agregar registro");

        } catch (Exception e) {
            responseGerente.put("success", false);
            responseGerente.put("message", "Error: " + e.getMessage());
            e.printStackTrace();
        }
        return responseGerente;
    }

    /**
     * Actualizar registro de personal
     */
    @PostMapping("/gerente/personal/actualizar")
    @ResponseBody
    public Map<String, Object> actualizarPersonalGerente(@RequestBody Map<String, Object> requestDataGerente, HttpSession session) {
        Map<String, Object> responseGerente = new HashMap<>();
        try {
            if (!validarSesionYRolGerente(session, "GERENTE")) {
                responseGerente.put("success", false);
                responseGerente.put("message", "No autorizado");
                return responseGerente;
            }

            System.out.println("=== DATOS RECIBIDOS PARA ACTUALIZAR (GERENTE) ===");
            requestDataGerente.forEach((key, value) -> {
                System.out.println(key + ": " + value + " (Tipo: " + (value != null ? value.getClass().getSimpleName() : "null") + ")");
            });

            // Convertir el Map a objeto Personal manejando correctamente los nÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Âºmeros
            Personal personalGerente = convertirMapAPersonalGerente(requestDataGerente);

            System.out.println("=== OBJETO PERSONAL CONVERTIDO (GERENTE) ===");
            System.out.println("ID: " + personalGerente.getId());
            System.out.println("Nombre: " + personalGerente.getNombreCompleto());
            System.out.println("Edad: " + personalGerente.getEdad());
            System.out.println("Puesto: " + personalGerente.getPuesto());
            System.out.println("TelÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©fono: " + personalGerente.getTelefono());

            int plantaSesion = obtenerPlantaSesion(session);
            PersonalDAO personalDAO = new PersonalDAO();
            Personal actualGerente = plantaSesion > 0
                    ? personalDAO.obtenerPorIdEnPlanta(personalGerente.getId(), Integer.valueOf(plantaSesion))
                    : personalDAO.obtenerPorId(personalGerente.getId());
            if (actualGerente == null) {
                responseGerente.put("success", false);
                responseGerente.put("message", "El registro no pertenece a tu planta");
                return responseGerente;
            }
            if (plantaSesion > 0) {
                personalGerente.setPlanta(String.valueOf(plantaSesion));
            }
            boolean actualizadoGerente = personalDAO.actualizarEnPlanta(personalGerente,
                    plantaSesion > 0 ? Integer.valueOf(plantaSesion) : null);
            responseGerente.put("success", actualizadoGerente);
            responseGerente.put("message", actualizadoGerente ? "Registro actualizado correctamente" : "Error al actualizar registro");

        } catch (Exception e) {
            System.out.println("ERROR en actualizarPersonalGerente: " + e.getMessage());
            e.printStackTrace();
            responseGerente.put("success", false);
            responseGerente.put("message", "Error: " + e.getMessage());
        }
        return responseGerente;
    }

    /**
     * MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©todo auxiliar para convertir Map a objeto Personal
     */
    private Personal convertirMapAPersonalGerente(Map<String, Object> datosGerente) {
        Personal personalGerente = new Personal();

        // Debug: mostrar todos los datos recibidos
        System.out.println("=== CONVERSIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN MAP A PERSONAL (GERENTE) ===");

        // Manejar todos los campos numÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©ricos de forma segura
        if (datosGerente.containsKey("id")) {
            Object idValueGerente = datosGerente.get("id");
            System.out.println("ID value: " + idValueGerente + " (Tipo: " + (idValueGerente != null ? idValueGerente.getClass().getSimpleName() : "null") + ")");
            personalGerente.setId(convertirAEnteroGerente(idValueGerente));
        }

        if (datosGerente.containsKey("edad")) {
            Object edadValueGerente = datosGerente.get("edad");
            System.out.println("Edad value: " + edadValueGerente + " (Tipo: " + (edadValueGerente != null ? edadValueGerente.getClass().getSimpleName() : "null") + ")");
            personalGerente.setEdad(convertirAEnteroGerente(edadValueGerente));
        }

        // Campos string
        personalGerente.setNombreCompleto(obtenerStringGerente(datosGerente, "nombreCompleto"));
        personalGerente.setPuesto(obtenerStringGerente(datosGerente, "puesto"));
        personalGerente.setTelefono(obtenerStringGerente(datosGerente, "telefono"));
        personalGerente.setSeguroSocial(obtenerStringGerente(datosGerente, "seguroSocial"));
        personalGerente.setPlanta(obtenerStringGerente(datosGerente, "planta"));
        personalGerente.setEstado(obtenerStringGerente(datosGerente, "estado"));
        personalGerente.setRfc(obtenerStringGerente(datosGerente, "rfc"));
        personalGerente.setCurp(obtenerStringGerente(datosGerente, "curp"));

        return personalGerente;
    }

    /**
     * MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©todo auxiliar para obtener valores string
     */
    private String obtenerStringGerente(Map<String, Object> datosGerente, String clave) {
        if (datosGerente.containsKey(clave)) {
            Object valueGerente = datosGerente.get(clave);
            if (valueGerente != null) {
                // Si es booleano "false", convertirlo a string vacÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â­o
                if (valueGerente instanceof Boolean) {
                    return ((Boolean) valueGerente) ? "true" : "";
                }
                return valueGerente.toString();
            }
        }
        return "";
    }

    /**
     * MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©todo auxiliar para convertir seguridad a entero
     */
    private int convertirAEnterosGerente(Object valorGerente) {
        if (valorGerente == null) {
            System.out.println("Valor nulo recibido para conversiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n a entero");
            return 0;
        }

        if (valorGerente instanceof Number) {
            return ((Number) valorGerente).intValue();
        }

        if (valorGerente instanceof String) {
            String strValGerente = (String) valorGerente;
            try {
                // Primero intenta como double y luego convierte a int
                double doubleValGerente = Double.parseDouble(strValGerente);
                return (int) doubleValGerente;
            } catch (NumberFormatException e) {
                System.out.println("Error al convertir string a nÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Âºmero: '" + strValGerente + "'");
                return 0;
            }
        }

        if (valorGerente instanceof Boolean) {
            // Si recibe un booleano, devolver 0 o 1
            return ((Boolean) valorGerente) ? 1 : 0;
        }

        System.out.println("Tipo de valor no soportado para conversiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n: " + valorGerente.getClass().getSimpleName());
        return 0;
    }

    @GetMapping("/gerente/inventario")
    public String verInventario(HttpSession session, Model model) {

        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/login";
        }

        if (!("GERENTE_PRODUCCION".equalsIgnoreCase(usuario.getRol().trim()) || "GERENTE".equalsIgnoreCase(usuario.getRol().trim()))) {
            return "redirect:/login";
        }

        int plantaId = usuario.getPlantaId();

        InventarioDAO inventarioDAO = new InventarioDAO();
        List<Inventario> inventario = inventarioDAO.listarPorPlanta(plantaId);

        System.out.println("ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¦ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã¢â‚¬Å“ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¦ Inventario de planta " + plantaId + ": " + inventario.size());

        model.addAttribute("listaInventarios", inventario); // OJO: plural como tu JSP
        return "redirect:/app?m=gerente_inventario";
    }

    @GetMapping("/gerente/unidades")
    public String mostrarUnidadesGerente(Model model, HttpSession session) {
        if (!validarSesionYRol(session, "GERENTE_PRODUCCION,GERENTE")) {
            return "redirect:/login";
        }

        Usuario usuario = (Usuario) session.getAttribute("usuario");
        UnidadMovilDAO dao = new UnidadMovilDAO();
        List<UnidadMovil> listaUnidades;

        if (usuario != null && usuario.getPlantaId() > 0) {
            listaUnidades = dao.listarPorPlantaId(usuario.getPlantaId());
        } else {
            listaUnidades = new ArrayList<>();
        }

        model.addAttribute("listaUnidades", listaUnidades);
        return "redirect:/app?m=gerente_unidades";
    }

// Dentro de tu AuthController, agrega el siguiente mÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©todo
    @PostMapping("/gerente/unidades")
    public void agregarUnidad(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession();
        Usuario usuario = (Usuario) session.getAttribute("usuario");

        if (usuario == null || !(usuario.getRol().equals("GERENTE_PRODUCCION") || usuario.getRol().equals("GERENTE"))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            // Capturamos los parÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡metros enviados desde el SweetAlert
            String tipo = request.getParameter("tipo");
            String marca = request.getParameter("marca");
            String modelo = request.getParameter("modelo");
            String placas = request.getParameter("placas");
            String motor = request.getParameter("motor");
            double kilometraje = Double.parseDouble(request.getParameter("kilometraje"));
            double diesel = Double.parseDouble(request.getParameter("consumoDiesel"));
            double gasolina = Double.parseDouble(request.getParameter("consumoGasolina"));

            // Creamos el objeto UnidadMovil
            UnidadMovil unidad = new UnidadMovil();
            unidad.setTipo(tipo);
            unidad.setMarca(marca);
            unidad.setModelo(modelo);
            unidad.setPlacas(placas);
            unidad.setMotor(motor);
            unidad.setKilometraje(kilometraje);
            unidad.setConsumoDiesel(diesel);
            unidad.setConsumoGasolina(gasolina);
            unidad.setPlanta(usuario.getPlantaId());

            UnidadMovilDAO dao = new UnidadMovilDAO();
            boolean exito = dao.insertar(unidad);

            if (exito) {
                response.getWriter().write("ok");
            } else {
                response.getWriter().write("error");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().write("error");
        }
    }

    @GetMapping("/gerente/miconcretera")
    public String verMiConcretera(Model model, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null || !(usuario.getRol().equals("GERENTE_PRODUCCION") || usuario.getRol().equals("GERENTE"))) {
            return "redirect:/login";
        }

        int plantaId = usuario.getPlantaId(); // filtramos por planta

        MiConcreteraDAO dao = new MiConcreteraDAO();

        // Traer datos de la concretera
        Concreteras concretera = dao.getConcretera(plantaId);
        model.addAttribute("concretera", concretera);

        double produccionTotal = dao.getProduccionTotal(plantaId);
        model.addAttribute("produccionTotal", produccionTotal);

        List<NotaVenta> ventasRecientes = dao.getVentasRecientes(plantaId);
        model.addAttribute("ventasRecientes", ventasRecientes);

        List<NotaVenta> pedidosPendientes = dao.getPedidosPendientes(plantaId);
        model.addAttribute("pedidosPendientes", pedidosPendientes);

        List<Inventario> inventarioCritico = dao.getInventarioCritico(plantaId, 10); // threshold = 10
        model.addAttribute("inventarioCritico", inventarioCritico);

        List<UnidadMovil> unidades = dao.getUnidades(plantaId);
        model.addAttribute("unidades", unidades);

        return "redirect:/app?m=gerente_miconcretera";
    }

    @GetMapping("/api/gerente/dashboard")
    @ResponseBody
    public ResponseEntity<?> apiGerenteDashboard(HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,GERENTE_PRODUCCION,GERENTE")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            int plantaId = usuario.getPlantaId();
            List<Agregado> inventarios = new AgregadoDAO().obtenerPorPlanta(plantaId);
            List<NotaVenta> notas = filtrarNotasPorPlanta(notaVentaDAO.listar(), plantaId);
            List<Remision> remisiones = filtrarRemisionesPorPlanta(remisionDAO.obtenerTodos(), plantaId);
            int remisionesPlanta = remisiones != null ? remisiones.size() : 0;
            List<UnidadMovil> unidades = new UnidadMovilDAO().listarPorPlantaId(usuario.getPlantaId());
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("inventarios", inventarios.size());
            out.put("notas", notas.size());
            out.put("remisiones", remisionesPlanta);
            out.put("unidades", unidades.size());
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/gerente/dosificacion")
    @ResponseBody
    public ResponseEntity<?> apiGerenteDosificacion(HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,GERENTE_PRODUCCION,GERENTE")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            List<Agregado> lista = new AgregadoDAO().obtenerPorPlanta(usuario.getPlantaId());
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("agregados", lista);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/gerente/formulas")
    @ResponseBody
    public ResponseEntity<?> apiGerenteFormulas(HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,GERENTE_PRODUCCION,GERENTE")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int plantaId = obtenerPlantaSesion(session);
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("formulas", new FormulasDAO().listarPorPlanta(plantaId));
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/gerente/inventario")
    @ResponseBody
    public ResponseEntity<?> apiGerenteInventario(HttpSession session) {
        if (!validarSesionYRol(session, "GERENTE_PRODUCCION,GERENTE")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int plantaId = obtenerPlantaSesion(session);
            List<Agregado> inventario = new AgregadoDAO().obtenerPorPlanta(plantaId);
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("inventarios", inventario);
            out.put("agregados", inventario);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/gerente/personal")
    @ResponseBody
    public ResponseEntity<?> apiGerentePersonal(HttpSession session) {
        if (!validarSesionYRol(session, "GERENTE_PRODUCCION,GERENTE")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            List<Personal> listaPersonal = new PersonalDAO().listarPorPlantaDelGerente(usuario.getId());
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("personal", listaPersonal);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/gerente/remisiones")
    @ResponseBody
    public ResponseEntity<?> apiGerenteRemisiones(HttpSession session) {
        if (!validarSesionYRol(session, "GERENTE_PRODUCCION,GERENTE")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            int plantaId = usuario.getPlantaId();
            List<Cliente> clientes = clienteDAO.obtenerTodos();
            List<Inventario> inventario = inventarioDAO.listarPorPlanta(plantaId);
            List<Frente> frentes = frenteDAO.obtenerTodos();
            List<NotaVenta> notas = filtrarNotasPorPlanta(notaVentaDAO.listar(), plantaId);
            List<Transportista> transportistas = transportistaDAO.obtenerTodos();
            List<Remision> remisiones = filtrarRemisionesPorPlanta(remisionDAO.obtenerTodos(), plantaId);
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("clientes", clientes);
            out.put("inventarios", inventario);
            out.put("frentes", frentes);
            out.put("notas", notas);
            out.put("transportistas", transportistas);
            out.put("remisiones", remisiones);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/gerente/unidades")
    @ResponseBody
    public ResponseEntity<?> apiGerenteUnidades(HttpSession session) {
        if (!validarSesionYRol(session, "GERENTE_PRODUCCION,GERENTE")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            List<UnidadMovil> lista = new UnidadMovilDAO().listarPorPlantaId(usuario.getPlantaId());
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("unidades", lista);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/gerente/miconcretera")
    @ResponseBody
    public ResponseEntity<?> apiGerenteMiConcretera(HttpSession session) {
        if (!validarSesionYRol(session, "GERENTE_PRODUCCION,GERENTE")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            int plantaId = usuario.getPlantaId();
            MiConcreteraDAO dao = new MiConcreteraDAO();
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("concretera", dao.getConcretera(plantaId));
            out.put("produccionTotal", dao.getProduccionTotal(plantaId));
            out.put("ventasRecientes", dao.getVentasRecientes(plantaId));
            out.put("pedidosPendientes", dao.getPedidosPendientes(plantaId));
            out.put("inventarioCritico", dao.getInventarioCritico(plantaId, 10));
            out.put("unidades", dao.getUnidades(plantaId));
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    /**
     * Eliminar registro de personal
     */
    @PostMapping("/gerente/personal/eliminar")
    @ResponseBody
    public Map<String, Object> eliminarPersonalGerente(@RequestBody Map<String, Object> requestGerente, HttpSession session) {
        Map<String, Object> responseGerente = new HashMap<>();
        try {
            if (!validarSesionYRolGerente(session, "GERENTE")) {
                responseGerente.put("success", false);
                responseGerente.put("message", "No autorizado");
                return responseGerente;
            }

            // Manejo seguro de la conversiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n del ID
            int idGerente = convertirAEnteroGerente(requestGerente.get("id"));
            int plantaSesion = obtenerPlantaSesion(session);
            PersonalDAO personalDAO = new PersonalDAO();
            Personal actualGerente = plantaSesion > 0
                    ? personalDAO.obtenerPorIdEnPlanta(idGerente, Integer.valueOf(plantaSesion))
                    : personalDAO.obtenerPorId(idGerente);
            if (actualGerente == null) {
                responseGerente.put("success", false);
                responseGerente.put("message", "El registro no pertenece a tu planta");
                return responseGerente;
            }
            boolean eliminadoGerente = personalDAO.eliminarEnPlanta(idGerente,
                    plantaSesion > 0 ? Integer.valueOf(plantaSesion) : null);

            responseGerente.put("success", eliminadoGerente);
            responseGerente.put("message", eliminadoGerente ? "Registro eliminado correctamente" : "Error al eliminar registro");

        } catch (Exception e) {
            responseGerente.put("success", false);
            responseGerente.put("message", "Error: " + e.getMessage());
            e.printStackTrace();
        }
        return responseGerente;
    }

    /**
     * MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©todo auxiliar para convertir seguridad a entero
     */
    private int convertirAEnteroGerente(Object valorGerente) {
        if (valorGerente == null) {
            throw new IllegalArgumentException("El valor no puede ser nulo");
        }

        if (valorGerente instanceof Number) {
            return ((Number) valorGerente).intValue();
        }

        if (valorGerente instanceof String) {
            String strValGerente = (String) valorGerente;
            try {
                // Primero intenta como double y luego convierte a int
                double doubleValGerente = Double.parseDouble(strValGerente);
                return (int) doubleValGerente;
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("El valor '" + strValGerente + "' no es un nÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Âºmero vÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡lido");
            }
        }

        throw new IllegalArgumentException("Tipo de valor no soportado: " + valorGerente.getClass().getName());
    }

    /**
     * MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©todo auxiliar para convertir Map a objeto Personal
     */
    private Personal convertirMapAPersonalesGerente(Map<String, Object> datosGerente) {
        Personal personalGerente = new Personal();

        // Manejar todos los campos numÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©ricos de forma segura
        if (datosGerente.containsKey("id")) {
            personalGerente.setId(convertirAEnteroGerente(datosGerente.get("id")));
        }

        if (datosGerente.containsKey("edad")) {
            personalGerente.setEdad(convertirAEnteroGerente(datosGerente.get("edad")));
        }

        // Campos string
        if (datosGerente.containsKey("nombreCompleto")) {
            personalGerente.setNombreCompleto(datosGerente.get("nombreCompleto").toString());
        }

        if (datosGerente.containsKey("puesto")) {
            personalGerente.setPuesto(datosGerente.get("puesto").toString());
        }

        if (datosGerente.containsKey("telefono")) {
            personalGerente.setTelefono(datosGerente.get("telefono").toString());
        }

        if (datosGerente.containsKey("seguroSocial")) {
            personalGerente.setSeguroSocial(datosGerente.get("seguroSocial").toString());
        }

        if (datosGerente.containsKey("planta")) {
            personalGerente.setPlanta(datosGerente.get("planta").toString());
        }

        if (datosGerente.containsKey("estado")) {
            personalGerente.setEstado(datosGerente.get("estado").toString());
        }

        if (datosGerente.containsKey("rfc")) {
            personalGerente.setRfc(datosGerente.get("rfc").toString());
        }

        if (datosGerente.containsKey("curp")) {
            personalGerente.setCurp(datosGerente.get("curp").toString());
        }

        return personalGerente;
    }

    /**
     * MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³dulo Laboratorio - GestiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n de FÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³rmulas
     */
    @GetMapping("/laboratorio/formulas")
    public String verFormulas(Model model, HttpSession session) {
        if (!validarSesionYRol(session, "LABORATORIO")) {
            return "redirect:/login";
        }

        Usuario usuario = (Usuario) session.getAttribute("usuario");
        FormulasDAO formulasDAO = new FormulasDAO(); // ya no pasa conexion
        model.addAttribute("formulas", formulasDAO.listarPorUsuarioYPlanta(usuario.getId(), usuario.getPlantaId()));
        return "redirect:/app?m=laboratorio_formulas";
    }

    @PostMapping("/laboratorio/formulas/guardar")
    public String guardarFormula(@ModelAttribute Formula formula, HttpSession session) {
        // Validar sesiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n y rol
        if (!validarSesionYRol(session, "LABORATORIO")) {
            return "redirect:/login";
        }

        // Obtener usuario de la sesiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        formula.setUsuarioId(usuario.getId());
        formula.setPlantaId(usuario.getPlantaId());

        // Insertar fÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³rmula usando DAO
        FormulasDAO formulasDAO = new FormulasDAO();
        boolean exito = formulasDAO.insertar(formula);

        // Redirigir de regreso a la lista de fÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³rmulas con parÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡metro de ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©xito
        return "redirect:/laboratorio/formulas?exito=" + exito;
    }

    @PostMapping("/laboratorio/formulas/eliminar")
    public String eliminarFormula(@RequestParam("id") int id, HttpSession session) {
        if (!validarSesionYRol(session, "LABORATORIO")) {
            return "redirect:/login";
        }

        Usuario usuario = (Usuario) session.getAttribute("usuario");
        FormulasDAO formulasDAO = new FormulasDAO(); // ya no pasa conexion
        boolean exito = formulasDAO.eliminar(id, usuario.getId());

        return "redirect:/laboratorio/formulas?eliminado=" + exito;
    }

    @PostMapping("/laboratorio/formulas/actualizar")
    public String actualizarFormula(@ModelAttribute Formula formula, HttpSession session) {
        if (!validarSesionYRol(session, "LABORATORIO")) {
            return "redirect:/login";
        }

        Usuario usuario = (Usuario) session.getAttribute("usuario");
        formula.setUsuarioId(usuario.getId());
        formula.setPlantaId(usuario.getPlantaId());

        FormulasDAO formulasDAO = new FormulasDAO(); // ya no pasa conexion
        boolean exito = formulasDAO.actualizar(formula);

        return "redirect:/laboratorio/formulas?actualizado=" + exito;
    }

    /**
     * MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³dulo Laboratorio - GestiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n de Pruebas de Calidad
     */
    @GetMapping("/laboratorio/pruebas")
    public String verPruebasCalidad(Model model, HttpSession session) {
        // 1. Validar que la sesiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n exista y sea el rol correcto
        if (!validarSesionYRol(session, "LABORATORIO")) {
            return "redirect:/login";
        }

        // 2. Obtener el usuario de la sesiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n para filtrar sus registros
        Usuario usuario = (Usuario) session.getAttribute("usuario");

        // 3. Cargar la lista de pruebas desde el DAO
        // Asumimos que el DAO tiene el mÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©todo listarPorUsuario
        PruebaCalidadDAO pruebaDAO = new PruebaCalidadDAO();
        model.addAttribute("pruebas", pruebaDAO.listarPorUsuario(usuario.getId()));

        // 4. Retornar la ruta del JSP (laboratorio/pruebas.jsp)
        return "redirect:/app?m=laboratorio_pruebas";
    }

    // ==================== MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œDULO CALIDAD ====================
    @GetMapping("/api/laboratorio/formulas")
    @ResponseBody
    public ResponseEntity<?> apiLaboratorioFormulas(HttpSession session) {
        if (!validarSesionYRol(session, "LABORATORIO")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            List<Formula> formulas = new FormulasDAO().listarPorUsuarioYPlanta(usuario.getId(), usuario.getPlantaId());
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("formulas", formulas);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @PostMapping("/api/laboratorio/formulas")
    @ResponseBody
    public ResponseEntity<?> apiGuardarFormula(@RequestBody Map<String, Object> payload, HttpSession session) {
        if (!validarSesionYRol(session, "LABORATORIO")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            Formula formula = new Formula();
            Object idObj = payload.get("id");
            int formulaId = convertirDatoEntero(idObj);
            if (formulaId > 0) {
                formula.setId(formulaId);
            }
            formula.setNombreFormula(String.valueOf(payload.getOrDefault("nombreFormula", "")));
            formula.setArena(new BigDecimal(String.valueOf(payload.getOrDefault("arena", "0"))));
            formula.setGrava(new BigDecimal(String.valueOf(payload.getOrDefault("grava", "0"))));
            formula.setCemento(new BigDecimal(String.valueOf(payload.getOrDefault("cemento", "0"))));
            formula.setAgua(new BigDecimal(String.valueOf(payload.getOrDefault("agua", "0"))));
            formula.setAditivo1(new BigDecimal(String.valueOf(payload.getOrDefault("aditivo1", "0"))));
            formula.setAditivo2(new BigDecimal(String.valueOf(payload.getOrDefault("aditivo2", "0"))));
            formula.setAditivo3(new BigDecimal(String.valueOf(payload.getOrDefault("aditivo3", "0"))));
            formula.setDiesel(new BigDecimal(String.valueOf(payload.getOrDefault("diesel", "0"))));
            formula.setD46(new BigDecimal(String.valueOf(payload.getOrDefault("d46", "0"))));
            formula.setB19(new BigDecimal(String.valueOf(payload.getOrDefault("b19", "0"))));
            formula.setGrava34(new BigDecimal(String.valueOf(payload.getOrDefault("grava34", "0"))));
            formula.setGrava38(new BigDecimal(String.valueOf(payload.getOrDefault("grava38", "0"))));
            formula.setPrecio(new BigDecimal(String.valueOf(payload.getOrDefault("precio", "0"))));
            formula.setUsuarioId(usuario.getId());
            formula.setPlantaId(usuario.getPlantaId());

            FormulasDAO dao = new FormulasDAO();
            boolean ok = formulaId > 0 ? dao.actualizar(formula) : dao.insertar(formula);
            if (!ok) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "No se pudo guardar la formula. Verifica columnas de tabla formulas y datos requeridos."));
            }
            return ResponseEntity.ok(Collections.singletonMap("success", true));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @DeleteMapping("/api/laboratorio/formulas/{id}")
    @ResponseBody
    public ResponseEntity<?> apiEliminarFormula(@PathVariable("id") int id, HttpSession session) {
        if (!validarSesionYRol(session, "LABORATORIO")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            boolean ok = new FormulasDAO().eliminar(id, usuario.getId());
            return ResponseEntity.ok(Collections.singletonMap("success", ok));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/laboratorio/pruebas")
    @ResponseBody
    public ResponseEntity<?> apiLaboratorioPruebas(HttpSession session) {
        if (!validarSesionYRol(session, "LABORATORIO")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            int plantaSesion = obtenerPlantaSesion(session);
            List<PruebaCalidad> pruebas = new PruebaCalidadDAO().listarPorUsuarioYPlanta(
                    usuario.getId(),
                    plantaSesion > 0 ? Integer.valueOf(plantaSesion) : null);
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("pruebas", pruebas);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @PostMapping("/laboratorio/pruebas/agregar")
    @ResponseBody
    public Map<String, Object> agregarPruebaCalidad(@RequestBody Map<String, Object> requestData, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!validarSesionYRol(session, "LABORATORIO")) {
                response.put("success", false);
                response.put("message", "No autorizado");
                return response;
            }

            // Mapeo Manual Seguro para evitar "Fallo TÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©cnico"
            PruebaCalidad p = new PruebaCalidad();
            p.setNotaVentaId(convertirDatoEntero(requestData.get("notaVentaId")));
            p.setResistenciaObjetivo(convertirDatoEntero(requestData.get("resistenciaObjetivo")));

            // Procesar Fecha (Viene como YYYY-MM-DD del input date)
            String fechaStr = String.valueOf(requestData.get("fechaColado"));
            if (fechaStr != null && !fechaStr.isEmpty()) {
                p.setFechaColado(java.sql.Date.valueOf(fechaStr));
            }

            p.setRevenimiento(convertirDatoDouble(requestData.get("revenimiento")));
            p.setTemperatura(convertirDatoDouble(requestData.get("temperatura")));

            // Al agregar, las rupturas inician en 0
            p.setR7(0.0);
            p.setR14(0.0);
            p.setR28(0.0);

            Usuario u = (Usuario) session.getAttribute("usuario");
            int plantaSesion = obtenerPlantaSesion(session);
            NotaVenta notaPrueba = notaVentaDAO.obtenerPorId(p.getNotaVentaId());
            if (notaPrueba == null || (plantaSesion > 0 && notaPrueba.getPlantaId() != plantaSesion)) {
                response.put("success", false);
                response.put("message", "La nota no pertenece a tu planta");
                return response;
            }
            p.setUsuarioId(u.getId());

            boolean exito = new PruebaCalidadDAO().insertar(p);
            response.put("success", exito);
            response.put("message", exito ? "Prueba registrada con ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©xito" : "Error al guardar en BD");

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/laboratorio/pruebas/eliminar")
    @ResponseBody
    public Map<String, Object> eliminarPruebaCalidad(@RequestBody Map<String, Object> requestData, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 1. Validar SesiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n y Rol
            if (!validarSesionYRol(session, "LABORATORIO")) {
                response.put("success", false);
                response.put("message", "No autorizado para realizar esta acciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n");
                return response;
            }

            // 2. Obtener el ID de forma segura
            int id = convertirDatoEntero(requestData.get("id"));

            if (id <= 0) {
                response.put("success", false);
                response.put("message", "ID de prueba no vÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡lido");
                return response;
            }

            // 3. Llamar al DAO para eliminar
            PruebaCalidadDAO pruebaDAO = new PruebaCalidadDAO();
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            int plantaSesion = obtenerPlantaSesion(session);
            PruebaCalidad actual = pruebaDAO.obtenerPorIdEnPlanta(id, usuario != null ? Integer.valueOf(usuario.getId()) : null,
                    plantaSesion > 0 ? Integer.valueOf(plantaSesion) : null);
            if (actual == null) {
                response.put("success", false);
                response.put("message", "La prueba no pertenece a tu planta");
                return response;
            }
            boolean exito = pruebaDAO.eliminarEnPlanta(id,
                    usuario != null ? Integer.valueOf(usuario.getId()) : null,
                    plantaSesion > 0 ? Integer.valueOf(plantaSesion) : null);

            response.put("success", exito);
            response.put("message", exito ? "La prueba ha sido eliminada correctamente" : "No se pudo eliminar el registro de la base de datos");

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Error tÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©cnico: " + e.getMessage());
        }
        return response;
    }

    // FUNCIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN DE APOYO PARA DECIMALES (Revenimiento, Temperatura, Rupturas)

    @PostMapping("/api/laboratorio/aprobaciones")
    @ResponseBody
    public ResponseEntity<?> apiAprobarSlump(@RequestBody Map<String, Object> payload, HttpSession session) {
        if (!validarSesionYRol(session, "LABORATORIO")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            int notaVentaId = convertirDatoEntero(payload.get("notaVentaId"));
            int formulaId = convertirDatoEntero(payload.get("formulaId"));
            BigDecimal slump = new BigDecimal(String.valueOf(payload.getOrDefault("slump", "0")));
            BigDecimal slumpMin = new BigDecimal(String.valueOf(payload.getOrDefault("slumpMin", "0")));
            BigDecimal slumpMax = new BigDecimal(String.valueOf(payload.getOrDefault("slumpMax", "0")));
            String observaciones = String.valueOf(payload.getOrDefault("observaciones", ""));
            String estadoManual = String.valueOf(payload.getOrDefault("estado", "")).trim().toUpperCase();
            String estado = ("APROBADO".equals(estadoManual) || "RECHAZADO".equals(estadoManual))
                    ? estadoManual
                    : (slump.compareTo(slumpMin) >= 0 && slump.compareTo(slumpMax) <= 0 ? "APROBADO" : "RECHAZADO");

            int plantaSesion = obtenerPlantaSesion(session);
            NotaVenta nota = notaVentaDAO.obtenerPorId(notaVentaId);
            if (nota == null || (plantaSesion > 0 && nota.getPlantaId() != plantaSesion)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Collections.singletonMap("message", "La nota no pertenece a tu planta"));
            }

            boolean ok = laboratorioAprobacionDAO.guardarAprobacion(
                    notaVentaId,
                    formulaId,
                    slump,
                    slumpMin,
                    slumpMax,
                    estado,
                    observaciones,
                    usuario.getId()
            );

            Map<String, Object> out = new HashMap<>();
            out.put("success", ok);
            out.put("estado", estado);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/laboratorio/aprobaciones/{notaVentaId}")
    @ResponseBody
    public ResponseEntity<?> apiObtenerAprobacionSlump(@PathVariable("notaVentaId") int notaVentaId, HttpSession session) {
        if (!validarSesionYRol(session, "LABORATORIO,GERENTE_PRODUCCION,GERENTE")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int plantaSesion = obtenerPlantaSesion(session);
            NotaVenta nota = notaVentaDAO.obtenerPorId(notaVentaId);
            if (nota == null || (plantaSesion > 0 && nota.getPlantaId() != plantaSesion)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Collections.singletonMap("message", "La nota no pertenece a tu planta"));
            }
            Map<String, Object> row = laboratorioAprobacionDAO.obtenerPorNota(notaVentaId);
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("aprobacion", row);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/laboratorio/slump/pendientes")
    @ResponseBody
    public ResponseEntity<?> apiLaboratorioSlumpPendientes(HttpSession session) {
        if (!validarSesionYRol(session, "LABORATORIO")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int planta = obtenerPlantaSesion(session);
            List<NotaVenta> notas = filtrarNotasPorPlanta(notaVentaDAO.listar(), planta);
            List<Map<String, Object>> pendientes = new ArrayList<>();
            for (NotaVenta n : notas) {
                if (n.getFormulaId() == null || n.getFormulaId() <= 0) continue;
                if (laboratorioAprobacionDAO.estaAprobada(n.getId())) continue;
                Map<String, Object> row = new HashMap<>();
                row.put("id", n.getId());
                row.put("formulaId", n.getFormulaId());
                row.put("cliente", n.getCliente());
                row.put("estadoVenta", n.getEstadoVenta());
                row.put("tipoPago", n.getTipoPago());
                row.put("fecha", n.getFecha());
                pendientes.add(row);
            }
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("notas", pendientes);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/gerente/cronograma")
    @ResponseBody
    public ResponseEntity<?> apiCronogramaProduccion(HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,GERENTE_PRODUCCION,GERENTE")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int planta = obtenerPlantaSesion(session);
            List<Map<String, Object>> cronograma = cronogramaProduccionDAO.listarPorPlanta(planta);
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("cronograma", cronograma);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @PostMapping("/api/gerente/produccion/surtir")
    @ResponseBody
    public ResponseEntity<?> apiSurtirPedido(@RequestBody Map<String, Object> payload, HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,GERENTE_PRODUCCION,GERENTE")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            int notaVentaId = convertirDatoEntero(payload.get("notaVentaId"));
            int formulaId = convertirDatoEntero(payload.get("formulaId"));
            BigDecimal volumen = new BigDecimal(String.valueOf(payload.getOrDefault("volumenM3", "0")));
            String destino = String.valueOf(payload.getOrDefault("destino", "Sin destino"));
            String observaciones = String.valueOf(payload.getOrDefault("observaciones", ""));
            int planta = obtenerPlantaSesion(session);

            SurtidoResultado resultado = produccionWorkflowService.surtirPedido(
                    notaVentaId,
                    formulaId,
                    volumen,
                    planta,
                    usuario.getId(),
                    destino,
                    observaciones
            );

            Map<String, Object> out = new HashMap<>();
            out.put("success", resultado.isSuccess());
            out.put("message", resultado.getMessage());
            out.put("remisionId", resultado.getRemisionId());
            out.put("folioRemision", resultado.getFolioRemision());
            out.put("volumenProgramadoM3", resultado.getVolumenProgramadoM3());
            out.put("volumenSurtidoM3", resultado.getVolumenSurtidoM3());
            out.put("volumenFaltanteM3", resultado.getVolumenFaltanteM3());
            out.put("estadoAgenda", resultado.getEstadoAgenda());
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/gerente/produccion/surtido/ficha")
    public void apiFichaSurtidoPdf(@RequestParam("notaVentaId") int notaVentaId,
                                   @RequestParam("formulaId") int formulaId,
                                   @RequestParam("volumenM3") BigDecimal volumenM3,
                                   @RequestParam(value = "destino", required = false) String destino,
                                   @RequestParam(value = "firmaGerente", required = false) String firmaGerente,
                                   @RequestParam(value = "firmaContador", required = false) String firmaContador,
                                   HttpSession session,
                                   HttpServletResponse response) throws IOException {
        if (!validarSesionYRol(session, "CONTADURIA,GERENTE_PRODUCCION,GERENTE")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        try {
            int planta = obtenerPlantaSesion(session);
            NotaVenta nv = notaVentaDAO.obtenerPorId(notaVentaId);
            if (nv == null || (planta > 0 && nv.getPlantaId() != planta)) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            Formula formula = null;
            for (Formula f : new FormulasDAO().listarPorPlanta(planta)) {
                if (f.getId() == formulaId) {
                    formula = f;
                    break;
                }
            }
            if (formula == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            Cliente cli = clienteDAO.obtenerPorId(nv.getCliente());
            BigDecimal m3 = volumenM3 != null && volumenM3.compareTo(BigDecimal.ZERO) > 0 ? volumenM3 : BigDecimal.ONE;

            BigDecimal arena = (formula.getArena() != null ? formula.getArena() : BigDecimal.ZERO).multiply(m3);
            BigDecimal grava = (formula.getGrava() != null ? formula.getGrava() : BigDecimal.ZERO).multiply(m3);
            BigDecimal cemento = (formula.getCemento() != null ? formula.getCemento() : BigDecimal.ZERO).multiply(m3);
            BigDecimal agua = (formula.getAgua() != null ? formula.getAgua() : BigDecimal.ZERO).multiply(m3);
            BigDecimal aditivo1 = (formula.getAditivo1() != null ? formula.getAditivo1() : BigDecimal.ZERO).multiply(m3);
            BigDecimal aditivo2 = (formula.getAditivo2() != null ? formula.getAditivo2() : BigDecimal.ZERO).multiply(m3);
            BigDecimal aditivo3 = (formula.getAditivo3() != null ? formula.getAditivo3() : BigDecimal.ZERO).multiply(m3);
            BigDecimal diesel = (formula.getDiesel() != null ? formula.getDiesel() : BigDecimal.ZERO).multiply(m3);
            BigDecimal d46 = (formula.getD46() != null ? formula.getD46() : BigDecimal.ZERO).multiply(m3);
            BigDecimal b19 = (formula.getB19() != null ? formula.getB19() : BigDecimal.ZERO).multiply(m3);
            BigDecimal grava34 = (formula.getGrava34() != null ? formula.getGrava34() : BigDecimal.ZERO).multiply(m3);
            BigDecimal grava38 = (formula.getGrava38() != null ? formula.getGrava38() : BigDecimal.ZERO).multiply(m3);

            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "inline; filename=ficha_surtido_nota_" + notaVentaId + ".pdf");
            Document doc = new Document();
            PdfWriter.getInstance(doc, response.getOutputStream());
            doc.open();
            Map<String, String> encabezado = new LinkedHashMap<>();
            encabezado.put("No. Nota", String.valueOf(notaVentaId));
            encabezado.put("Fecha", new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
            encabezado.put("Planta", String.valueOf(nv.getPlantaId()));
            encabezado.put("Formula", formula.getNombreFormula() + " (ID " + formulaId + ")");

            Map<String, String> cliente = new LinkedHashMap<>();
            cliente.put("Cliente", cli != null ? cli.getNombre() : "N/A");
            cliente.put("Obra", nvl(destino));
            cliente.put("Direccion de entrega", nvl(destino));
            cliente.put("Contacto", cli != null ? nvl(cli.getTelefono()) : "");

            List<String[]> detalle = new ArrayList<>();
            detalle.add(new String[]{m3.toPlainString(), "CEMENTO", "Consumo por formula", formatMoney(cemento), formatMoney(cemento)});
            detalle.add(new String[]{m3.toPlainString(), "ARENA", "Consumo por formula", formatMoney(arena), formatMoney(arena)});
            detalle.add(new String[]{m3.toPlainString(), "GRAVA", "Consumo por formula", formatMoney(grava), formatMoney(grava)});
            detalle.add(new String[]{m3.toPlainString(), "AGUA", "Consumo por formula", formatMoney(agua), formatMoney(agua)});
            if (aditivo1.compareTo(BigDecimal.ZERO) > 0) detalle.add(new String[]{m3.toPlainString(), "ADITIVO 1", "Consumo por formula", formatMoney(aditivo1), formatMoney(aditivo1)});
            if (aditivo2.compareTo(BigDecimal.ZERO) > 0) detalle.add(new String[]{m3.toPlainString(), "ADITIVO 2", "Consumo por formula", formatMoney(aditivo2), formatMoney(aditivo2)});
            if (aditivo3.compareTo(BigDecimal.ZERO) > 0) detalle.add(new String[]{m3.toPlainString(), "ADITIVO 3", "Consumo por formula", formatMoney(aditivo3), formatMoney(aditivo3)});
            if (diesel.compareTo(BigDecimal.ZERO) > 0) detalle.add(new String[]{m3.toPlainString(), "DIESEL", "Consumo por formula", formatMoney(diesel), formatMoney(diesel)});
            if (d46.compareTo(BigDecimal.ZERO) > 0) detalle.add(new String[]{m3.toPlainString(), "D46", "Consumo por formula", formatMoney(d46), formatMoney(d46)});
            if (b19.compareTo(BigDecimal.ZERO) > 0) detalle.add(new String[]{m3.toPlainString(), "B19", "Consumo por formula", formatMoney(b19), formatMoney(b19)});
            if (grava34.compareTo(BigDecimal.ZERO) > 0) detalle.add(new String[]{m3.toPlainString(), "GRAVA 3/4", "Consumo por formula", formatMoney(grava34), formatMoney(grava34)});
            if (grava38.compareTo(BigDecimal.ZERO) > 0) detalle.add(new String[]{m3.toPlainString(), "GRAVA 3/8", "Consumo por formula", formatMoney(grava38), formatMoney(grava38)});

            renderFichaPdf(doc, session, "FICHA DE SURTIDO DE PRODUCCION", encabezado, cliente, detalle,
                    0.0, 0.0, 0.0,
                    "Entrego: " + nvl(firmaGerente), "Recibio: " + nvl(firmaContador), "Vo.Bo.", nv.getPlantaId());
            doc.close();
        } catch (Exception ex) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/api/gerente/inventario/entrada")
    @ResponseBody
    public ResponseEntity<?> apiRegistrarEntradaAgregado(@RequestBody Map<String, Object> payload, HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,GERENTE_PRODUCCION,GERENTE")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            int plantaId = obtenerPlantaSesion(session);
            int proveedorId = convertirDatoEntero(payload.get("proveedorId"));
            String firmaProveedor = String.valueOf(payload.getOrDefault("firmaProveedor", ""));
            String firmaGerente = String.valueOf(payload.getOrDefault("firmaGerente", ""));
            String observaciones = String.valueOf(payload.getOrDefault("observaciones", ""));
            boolean surtioAntes = "SI".equalsIgnoreCase(String.valueOf(payload.getOrDefault("surtioAntes", "")))
                    || "true".equalsIgnoreCase(String.valueOf(payload.getOrDefault("surtioAntes", "false")));
            String fechaSurtidoStr = String.valueOf(payload.getOrDefault("fechaSurtido", "")).trim();
            Timestamp fechaRegistroOverride = null;
            if (surtioAntes) {
                if (fechaSurtidoStr.isEmpty()) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "Si se surtio antes, la fecha es obligatoria"));
                }
                try {
                    LocalDate fechaSurtido = LocalDate.parse(fechaSurtidoStr);
                    fechaRegistroOverride = Timestamp.valueOf(fechaSurtido.atStartOfDay());
                } catch (Exception ex) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "Fecha de surtido invalida. Usa formato yyyy-MM-dd"));
                }
            }

            if (proveedorId <= 0) {
                Object nuevoProvObj = payload.get("nuevoProveedor");
                if (!(nuevoProvObj instanceof Map<?, ?>)) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "Debes seleccionar un proveedor o capturar uno nuevo"));
                }
                Map<String, Object> nuevoProv = (Map<String, Object>) nuevoProvObj;
                String nombreProv = String.valueOf(nuevoProv.getOrDefault("nombre", "")).trim();
                if (nombreProv.isEmpty()) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "El nombre del nuevo proveedor es obligatorio"));
                }
                Proveedor p = new Proveedor();
                p.setNombre(nombreProv);
                p.setContacto(String.valueOf(nuevoProv.getOrDefault("contacto", "")).trim());
                p.setTelefono(String.valueOf(nuevoProv.getOrDefault("telefono", "")).trim());
                p.setCorreo(String.valueOf(nuevoProv.getOrDefault("correo", "")).trim());
                p.setDireccion(String.valueOf(nuevoProv.getOrDefault("direccion", "")).trim());
                int nuevoProveedorId = proveedorDAO.insertarYObtenerId(p);
                if (nuevoProveedorId <= 0) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "No se pudo crear el nuevo proveedor"));
                }
                proveedorId = nuevoProveedorId;
            }

            if (firmaProveedor.trim().isEmpty() || firmaGerente.trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "La nota de suministro requiere firma de proveedor y gerente"));
            }

            List<Integer> ids = new ArrayList<>();
            Object itemsObj = payload.get("items");
            if (itemsObj instanceof List<?>) {
                List<?> items = (List<?>) itemsObj;
                for (Object it : items) {
                    if (!(it instanceof Map<?, ?>)) {
                        continue;
                    }
                    Map<String, Object> item = (Map<String, Object>) it;
                    String materialTipo = String.valueOf(item.getOrDefault("materialTipo", ""));
                    String nombreEspecifico = String.valueOf(item.getOrDefault("nombreEspecifico", ""));
                    String materialTipoCanonico = normalizarClaveMaterial(materialTipo, nombreEspecifico);
                    String nombreEspecificoCanonico = nombreCanonicoMaterial(materialTipoCanonico);
                    BigDecimal cantidad = new BigDecimal(String.valueOf(item.getOrDefault("cantidad", "0")));
                    BigDecimal precioUnitario = new BigDecimal(String.valueOf(item.getOrDefault("precioUnitario", "0")));
                    String unidadMedida = String.valueOf(item.getOrDefault("unidadMedida", "kg"));
                    if (cantidad.compareTo(BigDecimal.ZERO) <= 0) {
                        continue;
                    }
                    int id = notaSuministroDAO.registrarEntradaConId(
                            plantaId,
                            materialTipoCanonico,
                            nombreEspecificoCanonico,
                            cantidad,
                            precioUnitario,
                            unidadMedida,
                            firmaProveedor,
                            firmaGerente,
                            proveedorId,
                            usuario.getId(),
                            observaciones,
                            fechaRegistroOverride
                    );
                    if (id > 0) {
                        ids.add(id);
                    }
                }
            } else {
                String materialTipo = String.valueOf(payload.getOrDefault("materialTipo", ""));
                String nombreEspecifico = String.valueOf(payload.getOrDefault("nombreEspecifico", ""));
                String materialTipoCanonico = normalizarClaveMaterial(materialTipo, nombreEspecifico);
                String nombreEspecificoCanonico = nombreCanonicoMaterial(materialTipoCanonico);
                BigDecimal cantidad = new BigDecimal(String.valueOf(payload.getOrDefault("cantidad", "0")));
                BigDecimal precioUnitario = new BigDecimal(String.valueOf(payload.getOrDefault("precioUnitario", "0")));
                String unidadMedida = String.valueOf(payload.getOrDefault("unidadMedida", "kg"));
                int id = notaSuministroDAO.registrarEntradaConId(
                        plantaId,
                        materialTipoCanonico,
                        nombreEspecificoCanonico,
                        cantidad,
                        precioUnitario,
                        unidadMedida,
                        firmaProveedor,
                        firmaGerente,
                        proveedorId,
                        usuario.getId(),
                        observaciones,
                        fechaRegistroOverride
                );
                if (id > 0) {
                    ids.add(id);
                }
            }

            Map<String, Object> out = new HashMap<>();
            out.put("success", !ids.isEmpty());
            out.put("ids", ids);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/gerente/entradas/meta")
    @ResponseBody
    public ResponseEntity<?> apiGerenteEntradasMeta(HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,GERENTE_PRODUCCION,GERENTE")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int plantaId = obtenerPlantaSesion(session);
            List<Proveedor> proveedores = proveedorDAO.listarTodos();
            List<Agregado> agregados = new AgregadoDAO().obtenerPorPlanta(plantaId);
            List<Map<String, String>> materialesBase = new ArrayList<>();
            materialesBase.add(materialMeta("CEMENTO", "Cemento", "kg"));
            materialesBase.add(materialMeta("ARENA", "Polvo", "kg"));
            materialesBase.add(materialMeta("AGUA", "Agua", "L"));
            materialesBase.add(materialMeta("ADITIVO1", "Fibra de polipropileno", "kg"));
            materialesBase.add(materialMeta("ADITIVO2", "Impermeabilizante integral", "kg"));
            materialesBase.add(materialMeta("DIESEL", "Diesel", "L"));
            materialesBase.add(materialMeta("D46", "D46", "ml"));
            materialesBase.add(materialMeta("B19", "B19", "ml"));
            materialesBase.add(materialMeta("GRAVA_3_4", "Grava 3/4", "kg"));
            materialesBase.add(materialMeta("GRAVA_3_8", "Grava 3/8", "kg"));
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("proveedores", proveedores);
            out.put("agregados", agregados);
            out.put("materialesBase", materialesBase);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/gerente/entradas/historial")
    @ResponseBody
    public ResponseEntity<?> apiGerenteEntradasHistorial(HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,GERENTE_PRODUCCION,GERENTE")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int plantaId = obtenerPlantaSesion(session);
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("historial", notaSuministroDAO.listarPorPlanta(plantaId));
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/gerente/entradas/{id}/pdf")
    public void apiGerenteEntradaPdf(@PathVariable("id") int id, HttpSession session, HttpServletResponse response) throws IOException {
        if (!validarSesionYRol(session, "CONTADURIA,GERENTE_PRODUCCION,GERENTE")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        int plantaId = obtenerPlantaSesion(session);
        Map<String, Object> row = notaSuministroDAO.obtenerPorId(id, plantaId);
        if (row == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "inline; filename=entrada_suministro_" + id + ".pdf");
        Document doc = new Document();
        try {
            PdfWriter.getInstance(doc, response.getOutputStream());
            doc.open();
            Map<String, String> encabezado = new LinkedHashMap<>();
            encabezado.put("No. Entrada", String.valueOf(row.get("id")));
            encabezado.put("Fecha", String.valueOf(row.get("fechaRegistro")));
            encabezado.put("Planta", String.valueOf(plantaId));
            encabezado.put("Proveedor", String.valueOf(row.get("proveedorNombre")));

            Map<String, String> cliente = new LinkedHashMap<>();
            cliente.put("Cliente", "Proveedor: " + String.valueOf(row.get("proveedorNombre")));
            cliente.put("Obra", "Almacen de planta");
            cliente.put("Direccion de entrega", "Inventario de agregados");
            cliente.put("Contacto", String.valueOf(row.get("proveedorNombre")));

            BigDecimal cantidadBd = new BigDecimal(String.valueOf(row.getOrDefault("cantidad", "0")));
            BigDecimal precioBd = new BigDecimal(String.valueOf(row.getOrDefault("precioUnitario", "0")));
            BigDecimal importeBd = cantidadBd.multiply(precioBd).setScale(2, java.math.RoundingMode.HALF_UP);
            String cantidadTxt = cantidadBd.toPlainString() + " " + String.valueOf(row.get("unidadMedida"));
            String precioTxt = formatMoney(precioBd);
            List<String[]> detalle = new ArrayList<>();
            detalle.add(new String[]{cantidadTxt, String.valueOf(row.get("materialTipo")),
                    String.valueOf(row.get("nombreEspecifico")) + " | Obs: " + nvl(row.get("observaciones")),
                    precioTxt, formatMoney(importeBd)});

            renderFichaPdf(doc, session, "NOTA DE SUMINISTRO DE AGREGADOS", encabezado, cliente, detalle,
                    importeBd.doubleValue(), 0.0, importeBd.doubleValue(),
                    "Entrego: " + String.valueOf(row.get("firmaProveedor")),
                    "Recibio: " + String.valueOf(row.get("firmaGerente")), "Vo.Bo.", plantaId);
        } catch (Exception ex) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        } finally {
            doc.close();
        }
    }

    @GetMapping("/api/comprador/alertas/stock-bajo")
    @ResponseBody
    public ResponseEntity<?> apiAlertasStockBajo(HttpSession session) {
        if (!validarSesionYRol(session, "COMPRADOR")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int planta = obtenerPlantaSesion(session);
            List<Agregado> alertas = new AgregadoDAO().obtenerStockBajo(planta);
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("alertas", alertas);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @PostMapping("/api/gerente/entradas/{id}/eliminar")
    @ResponseBody
    public ResponseEntity<?> apiGerenteEliminarEntrada(@PathVariable("id") int id, HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,GERENTE_PRODUCCION,GERENTE")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int plantaId = obtenerPlantaSesion(session);
            Map<String, Object> resultado = notaSuministroDAO.eliminarConReversaInventario(id, plantaId);
            boolean success = Boolean.TRUE.equals(resultado.get("success"));
            if (!success) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(resultado);
            }
            return ResponseEntity.ok(resultado);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    private Map<String, String> materialMeta(String value, String label, String unidad) {
        Map<String, String> row = new HashMap<>();
        row.put("value", value);
        row.put("label", label);
        row.put("unidad", unidad);
        return row;
    }

    @PostMapping("/api/contaduria/agregados/actualizar")
    @ResponseBody
    public ResponseEntity<?> apiContaduriaActualizarAgregado(@RequestBody Map<String, Object> payload, HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int planta = obtenerPlantaSesion(session);
            if (planta <= 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "Usuario sin planta asignada"));
            }
            Agregado agregado = new Agregado();
            agregado.setId(convertirDatoEntero(payload.get("id")));
            agregado.setMaterialTipo(String.valueOf(payload.getOrDefault("materialTipo", "")));
            agregado.setNombreEspecifico(String.valueOf(payload.getOrDefault("nombreEspecifico", "")));
            agregado.setCantidad(new BigDecimal(String.valueOf(payload.getOrDefault("cantidad", "0"))));
            agregado.setPrecioUnitario(new BigDecimal(String.valueOf(payload.getOrDefault("precioUnitario", "0"))));
            agregado.setUnidadMedida(String.valueOf(payload.getOrDefault("unidadMedida", "kg")));
            if (agregado.getId() <= 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "ID de agregado invalido"));
            }
            boolean ok = new AgregadoDAO().actualizar(agregado, planta);
            return ResponseEntity.ok(Collections.singletonMap("success", ok));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @PostMapping("/api/admin/produccion/surtir")
    @ResponseBody
    public ResponseEntity<?> apiAdminSurtirPedido(@RequestBody Map<String, Object> payload, HttpSession session) {
        if (!validarSesionYRol(session, "ADMINISTRACION,ADMIN,CONTADURIA")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            int notaVentaId = convertirDatoEntero(payload.get("notaVentaId"));
            int formulaId = convertirDatoEntero(payload.get("formulaId"));
            BigDecimal volumen = new BigDecimal(String.valueOf(payload.getOrDefault("volumenM3", "0")));
            String destino = String.valueOf(payload.getOrDefault("destino", "Sin destino"));
            String observaciones = String.valueOf(payload.getOrDefault("observaciones", ""));
            Integer unidadId = convertirDatoEnteroSeguro(payload.get("unidadId"));
            String placa = String.valueOf(payload.getOrDefault("placa", "")).trim();
            String chofer = String.valueOf(payload.getOrDefault("chofer", "")).trim();
            int planta = obtenerPlantaSesion(session);

            if ((placa == null || placa.isEmpty()) && unidadId != null && unidadId > 0) {
                List<Map<String, Object>> unidades = mantenimientoOperativoDAO.listarUnidades(planta > 0 ? planta : null);
                for (Map<String, Object> u : unidades) {
                    Integer idUnidad = convertirDatoEnteroSeguro(u.get("id"));
                    if (idUnidad != null && idUnidad.intValue() == unidadId.intValue()) {
                        placa = String.valueOf(u.getOrDefault("placas", "")).trim();
                        break;
                    }
                }
            }

            StringBuilder obs = new StringBuilder();
            if (observaciones != null && !observaciones.trim().isEmpty()) {
                obs.append(observaciones.trim());
            }
            if (unidadId != null && unidadId > 0) {
                if (obs.length() > 0) obs.append(" | ");
                obs.append("UnidadId=").append(unidadId);
            }
            if (placa != null && !placa.isEmpty()) {
                if (obs.length() > 0) obs.append(" | ");
                obs.append("Placa=").append(placa);
            }
            if (chofer != null && !chofer.isEmpty()) {
                if (obs.length() > 0) obs.append(" | ");
                obs.append("Chofer=").append(chofer);
            }

            SurtidoResultado resultado = produccionWorkflowService.surtirPedido(
                    notaVentaId,
                    formulaId,
                    volumen,
                    planta,
                    usuario != null ? usuario.getId() : 0,
                    destino,
                    obs.toString()
            );

            Map<String, Object> out = new HashMap<>();
            out.put("success", resultado.isSuccess());
            out.put("message", resultado.getMessage());
            out.put("remisionId", resultado.getRemisionId());
            out.put("folioRemision", resultado.getFolioRemision());
            out.put("volumenProgramadoM3", resultado.getVolumenProgramadoM3());
            out.put("volumenSurtidoM3", resultado.getVolumenSurtidoM3());
            out.put("volumenFaltanteM3", resultado.getVolumenFaltanteM3());
            out.put("estadoAgenda", resultado.getEstadoAgenda());
            out.put("unidadId", unidadId);
            out.put("placa", placa);
            out.put("chofer", chofer);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/formulas/precios/configuracion")
    @ResponseBody
    public ResponseEntity<?> apiFormulasPreciosConfiguracion(@RequestParam(value = "plantaId", required = false) Integer plantaId,
                                                             HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION,ADMIN,VENTA,GERENTE,GERENTE_PRODUCCION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            boolean esAdmin = usuario != null && "ADMIN".equalsIgnoreCase(usuario.getRol());
            int plantaSesion = obtenerPlantaSesion(session);
            Concreteras plantaSesionObj = plantaSesion > 0 ? obtenerConcreteraPorId(plantaSesion) : null;
            Integer plantaConsulta = esAdmin
                    ? ((plantaId != null && plantaId.intValue() > 0) ? plantaId : null)
                    : Integer.valueOf(plantaSesion);
            boolean tablaDisponible = precioFormulaConfigDAO.tablaExiste();
            boolean historialCapturaDisponible = precioFormulaConfigDAO.historialCapturaDisponible();
            boolean evidenciaPdfDisponible = precioFormulaConfigDAO.evidenciaPdfDisponible();

            Map<String, Object> actual = precioFormulaConfigDAO.obtenerConfiguracionActiva(
                    plantaConsulta != null && plantaConsulta.intValue() > 0 ? plantaConsulta : null);
            List<Map<String, Object>> pendientes = precioFormulaConfigDAO.listarPendientes(plantaConsulta);
            List<Map<String, Object>> aprobadas = precioFormulaConfigDAO.listarAprobadasResumen(plantaConsulta);
            List<Map<String, Object>> historial = precioFormulaConfigDAO.listarHistorial(plantaConsulta);

            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("tablaDisponible", tablaDisponible);
            out.put("historialCapturaDisponible", historialCapturaDisponible);
            out.put("evidenciaPdfDisponible", evidenciaPdfDisponible);
            out.put("esAdmin", esAdmin);
            out.put("canApprove", esAdmin);
            out.put("plantaSesion", plantaSesion);
            out.put("plantaSesionNombre", plantaSesionObj != null ? plantaSesionObj.getNombre() : "");
            out.put("plantaConsulta", plantaConsulta);
            out.put("defaults", precioFormulaConfigDAO.obtenerDefaults());
            out.put("actual", actual);
            out.put("pendientes", pendientes);
            out.put("aprobadas", aprobadas);
            out.put("historial", historial);
            if (esAdmin) {
                try {
                    out.put("concreteras", concreterasDAO.obtenerTodas());
                } catch (SQLException ignore) {
                    out.put("concreteras", new ArrayList<>());
                }
            }
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @PostMapping("/api/formulas/precios/configuracion")
    @ResponseBody
    public ResponseEntity<?> apiFormulasPreciosGuardarConfiguracion(@RequestBody Map<String, Object> payload,
                                                                    HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION,ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        if (!precioFormulaConfigDAO.tablaExiste()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap(
                    "message", "Falta aplicar la migracion de precios_formula_config antes de guardar configuraciones."));
        }
        if (!precioFormulaConfigDAO.historialCapturaDisponible()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap(
                    "message", "Falta aplicar la migracion db/migracion_precios_formula_historial_20260304.sql para guardar evidencia historica de captura."));
        }
        if (!precioFormulaConfigDAO.evidenciaPdfDisponible()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap(
                    "message", "Falta aplicar la migracion db/migracion_precios_formula_evidencia_pdf_20260304.sql para guardar los PDF de soporte."));
        }
        try {
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            boolean esAdmin = usuario != null && "ADMIN".equalsIgnoreCase(usuario.getRol());
            Integer plantaObjetivo = esAdmin
                    ? convertirDatoEnteroSeguro(payload.get("plantaId"))
                    : Integer.valueOf(obtenerPlantaSesion(session));
            if (plantaObjetivo == null || plantaObjetivo.intValue() <= 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap(
                        "message", "Debes indicar una planta valida para guardar la configuracion."));
            }

            BigDecimal costoOperacionM3 = parseBigDecimalSeguro(payload.get("costoOperacionM3"), "142.25");
            BigDecimal costoFleteM3 = parseBigDecimalSeguro(payload.get("costoFleteM3"), "144.00");
            BigDecimal margenPiso = parseBigDecimalSeguro(payload.get("margenPiso"), "0.12");
            BigDecimal margenComercial = parseBigDecimalSeguro(payload.get("margenComercial"), "0.18");
            BigDecimal margenLista = parseBigDecimalSeguro(payload.get("margenLista"), "0.22");
            BigDecimal volumenOperacionBaseM3 = parseBigDecimalNullable(payload.get("volumenOperacionBaseM3"));
            BigDecimal totalGastosOperacionMensuales = parseBigDecimalNullable(payload.get("totalGastosOperacionMensuales"));
            BigDecimal volumenFleteEntregadoM3 = parseBigDecimalNullable(payload.get("volumenFleteEntregadoM3"));
            BigDecimal totalGastosFleteMensuales = parseBigDecimalNullable(payload.get("totalGastosFleteMensuales"));
            String detalleOperacionJson = serializarComoJsonSeguro(payload.get("detalleOperacion"));
            String detalleFleteJson = serializarComoJsonSeguro(payload.get("detalleFlete"));
            String detalleMargenesJson = serializarComoJsonSeguro(payload.get("detalleMargenes"));
            List<PrecioFormulaConfigDAO.EvidenciaPdf> evidenciasPdf = parseEvidenciasPdf(payload.get("evidenciasPdf"));
            String observaciones = String.valueOf(payload.getOrDefault("observaciones", ""));
            java.sql.Date vigenciaDesde = parseSqlDateSeguro(payload.get("vigenciaDesde"));
            java.sql.Date vigenciaHasta = parseSqlDateSeguro(payload.get("vigenciaHasta"));

            Map<String, Object> saved = precioFormulaConfigDAO.crearPendiente(
                    plantaObjetivo,
                    costoOperacionM3,
                    costoFleteM3,
                    margenPiso,
                    margenComercial,
                    margenLista,
                    volumenOperacionBaseM3,
                    totalGastosOperacionMensuales,
                    detalleOperacionJson,
                    volumenFleteEntregadoM3,
                    totalGastosFleteMensuales,
                    detalleFleteJson,
                    detalleMargenesJson,
                    observaciones,
                    vigenciaDesde,
                    vigenciaHasta,
                    usuario != null ? usuario.getId() : null,
                    evidenciasPdf
            );
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("configuracion", saved);
            out.put("message", "Version guardada como pendiente de aprobacion.");
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @PostMapping("/api/formulas/precios/configuracion/{id}/aprobar")
    @ResponseBody
    public ResponseEntity<?> apiFormulasPreciosAprobarConfiguracion(@PathVariable("id") int id,
                                                                     @RequestBody(required = false) Map<String, Object> payload,
                                                                     HttpSession session) {
        if (!validarSesionYRol(session, "ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        if (!precioFormulaConfigDAO.tablaExiste()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap(
                    "message", "Falta aplicar la migracion de precios_formula_config antes de aprobar."));
        }
        try {
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            String comentario = payload == null ? "" : String.valueOf(payload.getOrDefault("comentario", ""));
            boolean ok = precioFormulaConfigDAO.aprobar(id, usuario != null ? usuario.getId() : null, comentario);
            if (!ok) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap(
                        "message", "No se pudo aprobar la configuracion solicitada."));
            }
            return ResponseEntity.ok(Collections.singletonMap("success", true));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/formulas/precios/configuracion/{id}/evidencias")
    @ResponseBody
    public ResponseEntity<?> apiFormulasPreciosConfiguracionEvidencias(@PathVariable("id") int id,
                                                                        HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION,ADMIN,VENTA,GERENTE,GERENTE_PRODUCCION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        if (!precioFormulaConfigDAO.tablaExiste()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap(
                    "message", "Falta aplicar la migracion de precios_formula_config para consultar configuraciones."));
        }
        try {
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            boolean esAdmin = usuario != null && "ADMIN".equalsIgnoreCase(usuario.getRol());
            int plantaSesion = obtenerPlantaSesion(session);

            Map<String, Object> configuracion = precioFormulaConfigDAO.obtenerPorId(id);
            if (configuracion == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Collections.singletonMap(
                        "message", "No se encontro la configuracion solicitada."));
            }

            Integer plantaConfiguracion = convertirDatoEnteroSeguro(configuracion.get("plantaId"));
            if (!esAdmin) {
                if (plantaSesion <= 0) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Collections.singletonMap(
                            "message", "Tu usuario no tiene planta asignada para consultar evidencia."));
                }
                if (plantaConfiguracion == null || plantaConfiguracion.intValue() != plantaSesion) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Collections.singletonMap(
                            "message", "No puedes consultar evidencia de otra planta."));
                }
            }

            List<Map<String, Object>> evidencias = precioFormulaConfigDAO.listarEvidencias(id);
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("configuracion", configuracion);
            out.put("evidencias", evidencias);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/formulas/precios/configuracion/{id}/evidencias/{evidenciaId}/pdf")
    public void apiFormulasPreciosConfiguracionEvidenciaPdf(@PathVariable("id") int id,
                                                            @PathVariable("evidenciaId") int evidenciaId,
                                                            HttpSession session,
                                                            HttpServletResponse response) throws IOException {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION,ADMIN,VENTA,GERENTE,GERENTE_PRODUCCION")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        if (!precioFormulaConfigDAO.tablaExiste()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        try {
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            boolean esAdmin = usuario != null && "ADMIN".equalsIgnoreCase(usuario.getRol());
            int plantaSesion = obtenerPlantaSesion(session);

            Map<String, Object> configuracion = precioFormulaConfigDAO.obtenerPorId(id);
            if (configuracion == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            Integer plantaConfiguracion = convertirDatoEnteroSeguro(configuracion.get("plantaId"));
            if (!esAdmin) {
                if (plantaSesion <= 0 || plantaConfiguracion == null || plantaConfiguracion.intValue() != plantaSesion) {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
            }

            Map<String, Object> evidencia = precioFormulaConfigDAO.obtenerEvidenciaPdf(id, evidenciaId);
            if (evidencia == null || evidencia.get("archivoPdf") == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            byte[] bytes = (byte[]) evidencia.get("archivoPdf");
            if (bytes == null || bytes.length <= 0) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            String mime = evidencia.get("mimeType") != null ? String.valueOf(evidencia.get("mimeType")).trim() : "application/pdf";
            if (mime.isEmpty()) {
                mime = "application/pdf";
            }
            String fileName = evidencia.get("nombreArchivo") != null ? String.valueOf(evidencia.get("nombreArchivo")).trim() : ("evidencia_" + evidenciaId + ".pdf");
            if (fileName.isEmpty()) {
                fileName = "evidencia_" + evidenciaId + ".pdf";
            }
            if (!fileName.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
                fileName = fileName + ".pdf";
            }

            response.setContentType(mime);
            response.setContentLength(bytes.length);
            String safeName = URLEncoder.encode(fileName, "UTF-8").replace("+", "%20");
            response.setHeader("Content-Disposition", "inline; filename*=UTF-8''" + safeName);
            response.getOutputStream().write(bytes);
            response.flushBuffer();
        } catch (Exception ex) {
            ex.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/api/formulas/precios/configuracion/{id}/rechazar")
    @ResponseBody
    public ResponseEntity<?> apiFormulasPreciosRechazarConfiguracion(@PathVariable("id") int id,
                                                                      @RequestBody(required = false) Map<String, Object> payload,
                                                                      HttpSession session) {
        if (!validarSesionYRol(session, "ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        if (!precioFormulaConfigDAO.tablaExiste()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap(
                    "message", "Falta aplicar la migracion de precios_formula_config antes de rechazar."));
        }
        try {
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            String comentario = payload == null ? "" : String.valueOf(payload.getOrDefault("comentario", ""));
            boolean ok = precioFormulaConfigDAO.rechazar(id, usuario != null ? usuario.getId() : null, comentario);
            if (!ok) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap(
                        "message", "No se pudo rechazar la configuracion solicitada."));
            }
            return ResponseEntity.ok(Collections.singletonMap("success", true));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/venta/formulas/{id}/precio")
    @ResponseBody
    public ResponseEntity<?> apiVentaPrecioFormula(@PathVariable("id") int formulaId,
                                                   @RequestParam(value = "m3", defaultValue = "1") BigDecimal m3,
                                                   @RequestParam(value = "distanciaKm", defaultValue = "30") BigDecimal distanciaKm,
                                                   @RequestParam(value = "zona", defaultValue = "") String zonaComercial,
                                                   @RequestParam(value = "costoOperacionM3", required = false) BigDecimal costoOperacionM3,
                                                   @RequestParam(value = "precioDiesel", required = false) BigDecimal precioDiesel,
                                                   @RequestParam(value = "costoKm", required = false) BigDecimal costoKm,
                                                   @RequestParam(value = "costoKmExcedente", required = false) BigDecimal costoKmExcedente,
                                                   @RequestParam(value = "kmIncluidos", required = false) BigDecimal kmIncluidos,
                                                   @RequestParam(value = "viajes", required = false) Integer viajes,
                                                   @RequestParam(value = "utilidad", required = false) BigDecimal utilidad,
                                                   @RequestParam(value = "iva", required = false) BigDecimal iva,
                                                   @RequestParam(value = "factorZona", required = false) BigDecimal factorZona,
                                                   HttpSession session) {
        if (!validarSesionYRol(session, "VENTA,ADMIN,GERENTE,GERENTE_PRODUCCION,CONTADURIA,ADMINISTRACION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int planta = obtenerPlantaSesion(session);
            BigDecimal costoKmExcedenteFinal = (costoKmExcedente != null)
                    ? costoKmExcedente
                    : ((costoKm != null) ? costoKm : precioDiesel);
            Map<String, Object> calculo = calcularPrecioFormulaVenta(
                    formulaId, m3, planta, distanciaKm, zonaComercial,
                    costoOperacionM3, costoKmExcedenteFinal, kmIncluidos, viajes, utilidad, iva);
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("configuracionActiva", obtenerConfigPrecioFormulaActiva(planta));
            out.putAll(calculo);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/formulas/precios/lista")
    @ResponseBody
    public ResponseEntity<?> apiFormulasPreciosLista(@RequestParam(value = "m3", defaultValue = "1") BigDecimal m3,
                                                     HttpSession session) {
        if (!validarSesionYRol(session, "VENTA,CONTADURIA,ADMINISTRACION,ADMIN,GERENTE,GERENTE_PRODUCCION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int planta = obtenerPlantaSesion(session);
            BigDecimal volumen = (m3 == null || m3.compareTo(BigDecimal.ZERO) <= 0) ? BigDecimal.ONE : m3;
            List<Map<String, Object>> lista = new ArrayList<>();
            for (Formula f : new FormulasDAO().listarPorPlanta(planta)) {
                if (f == null || f.getId() == null) {
                    continue;
                }
                Map<String, Object> row = calcularPrecioFormulaGasto(f.getId(), volumen, planta);
                lista.add(row);
            }
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("m3", volumen);
            out.put("tipoLista", "GASTO");
            out.put("formulas", lista);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/formulas/precios/venta/lista")
    @ResponseBody
    public ResponseEntity<?> apiFormulasPreciosVentaLista(@RequestParam(value = "m3", defaultValue = "1") BigDecimal m3,
                                                          @RequestParam(value = "distanciaKm", defaultValue = "30") BigDecimal distanciaKm,
                                                          @RequestParam(value = "zona", defaultValue = "") String zonaComercial,
                                                          @RequestParam(value = "costoOperacionM3", required = false) BigDecimal costoOperacionM3,
                                                          @RequestParam(value = "precioDiesel", required = false) BigDecimal precioDiesel,
                                                          @RequestParam(value = "costoKm", required = false) BigDecimal costoKm,
                                                          @RequestParam(value = "costoKmExcedente", required = false) BigDecimal costoKmExcedente,
                                                          @RequestParam(value = "kmIncluidos", required = false) BigDecimal kmIncluidos,
                                                          @RequestParam(value = "viajes", required = false) Integer viajes,
                                                          @RequestParam(value = "utilidad", required = false) BigDecimal utilidad,
                                                          @RequestParam(value = "iva", required = false) BigDecimal iva,
                                                          @RequestParam(value = "factorZona", required = false) BigDecimal factorZona,
                                                          HttpSession session) {
        if (!validarSesionYRol(session, "VENTA,CONTADURIA,ADMINISTRACION,ADMIN,GERENTE,GERENTE_PRODUCCION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int planta = obtenerPlantaSesion(session);
            BigDecimal volumen = (m3 == null || m3.compareTo(BigDecimal.ZERO) <= 0) ? BigDecimal.ONE : m3;
            BigDecimal costoKmExcedenteFinal = (costoKmExcedente != null)
                    ? costoKmExcedente
                    : ((costoKm != null) ? costoKm : precioDiesel);
            List<Map<String, Object>> lista = new ArrayList<>();
            for (Formula f : new FormulasDAO().listarPorPlanta(planta)) {
                if (f == null || f.getId() == null) {
                    continue;
                }
                Map<String, Object> row = calcularPrecioFormulaVenta(
                        f.getId(), volumen, planta, distanciaKm, zonaComercial,
                        costoOperacionM3, costoKmExcedenteFinal, kmIncluidos, viajes, utilidad, iva);
                lista.add(row);
            }
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("m3", volumen);
            out.put("distanciaKm", distanciaKm == null ? BigDecimal.ZERO : distanciaKm);
            out.put("zonaComercial", zonaComercial);
            out.put("tipoLista", "VENTA");
            out.put("configuracionActiva", obtenerConfigPrecioFormulaActiva(planta));
            out.put("formulas", lista);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @PostMapping("/api/gerente/mantenimiento/solicitar")
    @ResponseBody
    public ResponseEntity<?> apiGerenteSolicitarMantenimiento(@RequestBody Map<String, Object> payload, HttpSession session) {
        if (!validarSesionYRol(session, "GERENTE_PRODUCCION,GERENTE")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            int unidadId = convertirDatoEntero(payload.get("unidadId"));
            String descripcion = String.valueOf(payload.getOrDefault("descripcionProblema", payload.getOrDefault("descripcion", ""))).trim();
            if (descripcion.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", "Descripcion de problema requerida"));
            }

            String tipoCamion = String.valueOf(payload.getOrDefault("tipoCamion", "")).trim();
            if (unidadId > 0) {
                List<UnidadMovil> unidades = new UnidadMovilDAO().listarPorPlantaId(usuario.getPlantaId());
                UnidadMovil encontrada = null;
                for (UnidadMovil u : unidades) {
                    if (u.getId() == unidadId) {
                        encontrada = u;
                        break;
                    }
                }
                if (encontrada != null) {
                    tipoCamion = (encontrada.getTipo() != null ? encontrada.getTipo() : "Unidad")
                            + " | Placas: " + (encontrada.getPlacas() != null ? encontrada.getPlacas() : "N/D")
                            + " | Modelo: " + (encontrada.getModelo() != null ? encontrada.getModelo() : "N/D");
                } else if (tipoCamion.isEmpty()) {
                    tipoCamion = "Unidad movil ID " + unidadId;
                }
            }
            if (tipoCamion.isEmpty()) {
                tipoCamion = "Unidad movil (no especificada)";
            }

            Mantenimiento solicitud = new Mantenimiento();
            solicitud.setTipoCamion(tipoCamion);
            solicitud.setDescripcionProblema(descripcion);
            solicitud.setResponsableGerente(usuario.getNombreCompleto());
            solicitud.setFechaSolicitud(new java.util.Date());
            mantenimientoDAO.insertarSolicitud(solicitud);

            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("message", "Solicitud de mantenimiento registrada");
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/mantenimiento/solicitudes")
    @ResponseBody
    public ResponseEntity<?> apiMantenimientoSolicitudes(HttpSession session) {
        if (!validarSesionYRol(session, "MANTENIMIENTO,CONTADURIA,ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            List<Mantenimiento> lista = mantenimientoDAO.obtenerTodos();
            Map<String, Object> out = new HashMap<>();
            out.put("success", true);
            out.put("solicitudes", lista);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/mantenimiento/solicitudes/{id}/ficha")
    public void apiMantenimientoFicha(@PathVariable("id") int id, HttpSession session, HttpServletResponse response) throws IOException {
        if (!validarSesionYRol(session, "MANTENIMIENTO,CONTADURIA,ADMIN,ADMINISTRACION,GERENTE_PRODUCCION,GERENTE")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        try {
            Mantenimiento m = mantenimientoDAO.obtenerPorId(id);
            if (m == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "inline; filename=ficha_mantenimiento_" + id + ".pdf");
            Document doc = new Document();
            PdfWriter.getInstance(doc, response.getOutputStream());
            doc.open();
            Map<String, String> encabezado = new LinkedHashMap<>();
            encabezado.put("No. Solicitud", String.valueOf(m.getId()));
            encabezado.put("Folio", String.valueOf(m.getFolio()));
            encabezado.put("Fecha", String.valueOf(m.getFechaSolicitud()));
            encabezado.put("Estado", String.valueOf(m.getEstado()));

            Map<String, String> cliente = new LinkedHashMap<>();
            cliente.put("Cliente", "Operacion interna");
            cliente.put("Obra", "Mantenimiento de unidad movil");
            cliente.put("Direccion de entrega", nvl(m.getTipoCamion()));
            cliente.put("Contacto", nvl(m.getResponsableGerente()));

            List<String[]> detalle = new ArrayList<>();
            detalle.add(new String[]{"1.00", "SERVICIO", "Descripcion: " + nvl(m.getDescripcionProblema()),
                    formatMoney(m.getPresupuesto()), formatMoney(m.getPresupuesto())});

            renderFichaPdf(doc, session, "FICHA DE MANTENIMIENTO", encabezado, cliente, detalle,
                    m.getPresupuesto(), 0.0, 0.0,
                    "Entrego", "Recibio", "Vo.Bo.", obtenerPlantaSesion(session));
            doc.close();
        } catch (Exception ex) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/api/mantenimiento/solicitudes/{id}/aceptar")
    @ResponseBody
    public ResponseEntity<?> apiMantenimientoAceptar(@PathVariable("id") int id, @RequestBody Map<String, Object> payload, HttpSession session) {
        if (!validarSesionYRol(session, "MANTENIMIENTO,CONTADURIA,ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            double presupuesto = convertirDatoDouble(payload.get("presupuesto"));
            boolean ok = mantenimientoDAO.aprobarSolicitud(id, presupuesto);
            return ResponseEntity.ok(Collections.singletonMap("success", ok));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @PostMapping("/api/mantenimiento/solicitudes/{id}/rechazar")
    @ResponseBody
    public ResponseEntity<?> apiMantenimientoRechazar(@PathVariable("id") int id, HttpSession session) {
        if (!validarSesionYRol(session, "MANTENIMIENTO,CONTADURIA,ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            boolean ok = mantenimientoDAO.rechazarSolicitud(id);
            return ResponseEntity.ok(Collections.singletonMap("success", ok));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/mantenimiento/unidades")
    @ResponseBody
    public ResponseEntity<?> apiMantenimientoUnidades(HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION,ADMIN,MANTENIMIENTO,GERENTE,GERENTE_PRODUCCION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        Map<String, Object> out = new HashMap<>();
        out.put("success", true);
        out.put("unidades", new ArrayList<>());
        try {
            int planta = obtenerPlantaSesion(session);
            out.put("success", true);
            out.put("unidades", mantenimientoOperativoDAO.listarUnidades(planta > 0 ? planta : null));
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            out.put("warning", ex.getMessage());
            return ResponseEntity.ok(out);
        }
    }

    @PostMapping("/api/mantenimiento/unidades")
    @ResponseBody
    public ResponseEntity<?> apiMantenimientoGuardarUnidad(@RequestBody Map<String, Object> payload, HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION,ADMIN,MANTENIMIENTO,GERENTE,GERENTE_PRODUCCION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            int planta = obtenerPlantaSesion(session);
            int id = mantenimientoOperativoDAO.guardarUnidad(payload, planta > 0 ? planta : null);
            Map<String, Object> out = new HashMap<>();
            out.put("success", id > 0);
            out.put("id", id);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/mantenimiento/bitacora")
    @ResponseBody
    public ResponseEntity<?> apiMantenimientoBitacora(
            @RequestParam(value = "unidadId", required = false) Integer unidadId,
            HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION,ADMIN,MANTENIMIENTO,GERENTE,GERENTE_PRODUCCION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        Map<String, Object> out = new HashMap<>();
        out.put("success", true);
        out.put("bitacora", new ArrayList<>());
        try {
            int planta = obtenerPlantaSesion(session);
            out.put("success", true);
            out.put("bitacora", mantenimientoOperativoDAO.listarBitacora(planta > 0 ? planta : null, unidadId));
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            out.put("warning", ex.getMessage());
            return ResponseEntity.ok(out);
        }
    }

    @PostMapping("/api/mantenimiento/bitacora")
    @ResponseBody
    public ResponseEntity<?> apiMantenimientoGuardarBitacora(@RequestBody Map<String, Object> payload, HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION,ADMIN,MANTENIMIENTO,GERENTE,GERENTE_PRODUCCION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            int planta = obtenerPlantaSesion(session);
            int id = mantenimientoOperativoDAO.guardarBitacora(payload, planta, usuario != null ? usuario.getId() : 0);
            Map<String, Object> out = new HashMap<>();
            out.put("success", id > 0);
            out.put("id", id);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/mantenimiento/bitacora/{id}/pdf")
    public void apiMantenimientoBitacoraPdf(@PathVariable("id") int id, HttpSession session, HttpServletResponse response) throws IOException {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION,ADMIN,MANTENIMIENTO,GERENTE,GERENTE_PRODUCCION")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        try {
            Map<String, Object> b = mantenimientoOperativoDAO.obtenerBitacoraPorId(id);
            if (b == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            int plantaSesion = obtenerPlantaSesion(session);
            Integer plantaBit = convertirDatoEnteroSeguro(b.get("plantaId"));
            if (plantaSesion > 0 && plantaBit != null && plantaBit > 0 && plantaBit != plantaSesion) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "inline; filename=bitacora_mantenimiento_" + id + ".pdf");
            Document doc = new Document(PageSize.A4, 28, 28, 28, 28);
            PdfWriter.getInstance(doc, response.getOutputStream());
            doc.open();

            Map<String, String> encabezado = new LinkedHashMap<>();
            encabezado.put("Folio", "MNT-" + id);
            encabezado.put("Fecha", nvl(String.valueOf(b.get("fecha"))));
            encabezado.put("Unidad OLLA", nvl(String.valueOf(b.get("unidad"))) + " " + nvl(String.valueOf(b.get("placas"))));
            encabezado.put("Planta ID", String.valueOf(b.get("plantaId")));

            Map<String, String> cliente = new LinkedHashMap<>();
            cliente.put("Descripcion de la reparacion", String.valueOf(b.get("descripcionReparacion")));
            cliente.put("Piezas reemplazadas/desechadas", String.valueOf(b.get("piezasReemplazadas")));
            cliente.put("Gestiona (nombre y firma)", nvl(String.valueOf(b.get("gestionaNombre"))) + " / " + nvl(String.valueOf(b.get("gestionaFirma"))));
            cliente.put("Mecanico a cargo (nombre y firma)", nvl(String.valueOf(b.get("mecanicoNombre"))) + " / " + nvl(String.valueOf(b.get("mecanicoFirma"))));
            cliente.put("Revisa (nombre y firma)", nvl(String.valueOf(b.get("revisaNombre"))) + " / " + nvl(String.valueOf(b.get("revisaFirma"))));

            List<String[]> detalle = new ArrayList<>();
            detalle.add(new String[]{"1", "SERVICIO", nvl(String.valueOf(b.get("descripcionReparacion"))), "$0.00", "$0.00"});

            renderFichaPdf(doc, session, "BITACORA DE MANTENIMIENTO", encabezado, cliente, detalle, 0.0, 0.0, 0.0,
                    nvl(String.valueOf(b.get("gestionaNombre"))) + " / " + nvl(String.valueOf(b.get("gestionaFirma"))),
                    nvl(String.valueOf(b.get("mecanicoNombre"))) + " / " + nvl(String.valueOf(b.get("mecanicoFirma"))),
                    nvl(String.valueOf(b.get("revisaNombre"))) + " / " + nvl(String.valueOf(b.get("revisaFirma"))),
                    plantaBit);
            doc.close();
        } catch (Exception ex) {
            ex.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/api/mantenimiento/diesel-cargas")
    @ResponseBody
    public ResponseEntity<?> apiMantenimientoDieselCargas(HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION,ADMIN,MANTENIMIENTO,GERENTE,GERENTE_PRODUCCION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        Map<String, Object> out = new HashMap<>();
        out.put("success", true);
        out.put("cargas", new ArrayList<>());
        try {
            int planta = obtenerPlantaSesion(session);
            out.put("success", true);
            out.put("cargas", mantenimientoOperativoDAO.listarCargasDiesel(planta > 0 ? planta : null));
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            out.put("warning", ex.getMessage());
            return ResponseEntity.ok(out);
        }
    }

    @PostMapping("/api/mantenimiento/diesel-cargas")
    @ResponseBody
    public ResponseEntity<?> apiMantenimientoRegistrarDiesel(@RequestBody Map<String, Object> payload, HttpSession session) {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION,ADMIN,MANTENIMIENTO,GERENTE,GERENTE_PRODUCCION")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado"));
        }
        try {
            Usuario usuario = (Usuario) session.getAttribute("usuario");
            int planta = obtenerPlantaSesion(session);
            int id = mantenimientoOperativoDAO.registrarCargaDiesel(payload, planta, usuario != null ? usuario.getId() : 0);
            Map<String, Object> out = new HashMap<>();
            out.put("success", id > 0);
            out.put("id", id);
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("message", ex.getMessage()));
        }
    }

    @GetMapping("/api/mantenimiento/diesel-cargas/{id}/pdf")
    public void apiMantenimientoDieselPdf(@PathVariable("id") int id, HttpSession session, HttpServletResponse response) throws IOException {
        if (!validarSesionYRol(session, "CONTADURIA,ADMINISTRACION,ADMIN,MANTENIMIENTO,GERENTE,GERENTE_PRODUCCION")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        try {
            Map<String, Object> c = mantenimientoOperativoDAO.obtenerCargaDieselPorId(id);
            if (c == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            int plantaSesion = obtenerPlantaSesion(session);
            Integer plantaCarga = convertirDatoEnteroSeguro(c.get("plantaId"));
            if (plantaSesion > 0 && plantaCarga != null && plantaCarga > 0 && plantaCarga != plantaSesion) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "inline; filename=carga_diesel_" + id + ".pdf");
            Document doc = new Document(PageSize.A4, 28, 28, 28, 28);
            PdfWriter.getInstance(doc, response.getOutputStream());
            doc.open();

            Map<String, String> encabezado = new LinkedHashMap<>();
            encabezado.put("Folio", "DSL-" + id);
            encabezado.put("Fecha", nvl(String.valueOf(c.get("fechaCarga"))));
            encabezado.put("Placa", nvl(String.valueOf(c.get("placa"))));
            encabezado.put("Conductor", nvl(String.valueOf(c.get("conductor"))));

            Map<String, String> cliente = new LinkedHashMap<>();
            cliente.put("Vehiculo", nvl(String.valueOf(c.get("vehiculo"))));
            cliente.put("Unidad", nvl(String.valueOf(c.get("unidad"))));
            cliente.put("Kilometraje", nvl(String.valueOf(c.get("kilometraje"))));
            cliente.put("Vendedor", nvl(String.valueOf(c.get("vendedor"))));

            double importe = convertirDatoDouble(c.get("importe"));
            double comision = convertirDatoDouble(c.get("comision"));
            cliente.put("Comision", formatMoney(comision));
            double subtotal = importe - comision;
            if (subtotal < 0) subtotal = 0;

            List<String[]> detalle = new ArrayList<>();
            detalle.add(new String[]{
                    nvl(String.valueOf(c.get("litros"))),
                    "DIESEL",
                    "Recarga de diesel a unidad",
                    formatMoney(subtotal),
                    formatMoney(importe)
            });

            renderFichaPdf(doc, session, "CARGA DE DIESEL", encabezado, cliente, detalle,
                    subtotal, 0.0, importe,
                    "Gestiona", "Mecanico", "Revisa", plantaCarga);
            doc.close();
        } catch (Exception ex) {
            ex.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private double convertirDatoDouble(Object valor) {
        if (valor == null || valor.toString().trim().isEmpty()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(valor.toString());
        } catch (Exception e) {
            return 0.0;
        }
    }

    private Integer convertirDatoEnteroSeguro(Object valor) {
        if (valor == null) return null;
        try {
            String s = String.valueOf(valor).trim();
            if (s.isEmpty()) return null;
            return Integer.parseInt(s);
        } catch (Exception ex) {
            return null;
        }
    }

    private java.sql.Timestamp parseFechaProgramada(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return null;
        }
        try {
            String normalizado = valor.trim().replace("T", " ");
            if (normalizado.length() == 16) {
                normalizado = normalizado + ":00";
            }
            return java.sql.Timestamp.valueOf(normalizado);
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â©todo de validaciÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n de sesiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n y rol para gerente
     */
    private boolean validarSesionYRolGerente(HttpSession session, String rolRequerido) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return false;
        }
        String rol = usuario.getRol() != null ? usuario.getRol().toUpperCase() : "";
        String requerido = rolRequerido != null ? rolRequerido.toUpperCase() : "";
        if ("GERENTE".equals(requerido)) {
            return "GERENTE".equals(rol) || "GERENTE_PRODUCCION".equals(rol);
        }
        return requerido.equals(rol);
    }


    private int obtenerPlantaSesion(HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return 0;
        }
        if ("ADMIN".equalsIgnoreCase(usuario.getRol())) {
            return 0;
        }
        return usuario.getPlantaId();
    }

    private List<NotaVenta> filtrarNotasPorPlanta(List<NotaVenta> notas, int plantaId) {
        if (notas == null || plantaId <= 0) {
            return notas;
        }
        List<NotaVenta> filtradas = new ArrayList<>();
        for (NotaVenta nv : notas) {
            if (nv != null && nv.getPlantaId() == plantaId) {
                filtradas.add(nv);
            }
        }
        return filtradas;
    }

    private NotaVenta obtenerNotaVentaEnPlanta(int notaVentaId, int plantaId) {
        NotaVenta nota = notaVentaDAO.obtenerPorId(notaVentaId);
        if (nota == null) {
            return null;
        }
        if (plantaId > 0 && nota.getPlantaId() != plantaId) {
            return null;
        }
        return nota;
    }

    private List<Remision> filtrarRemisionesPorPlanta(List<Remision> remisiones, int plantaId) {
        if (remisiones == null || plantaId <= 0) {
            return remisiones;
        }
        List<Remision> filtradas = new ArrayList<>();
        for (Remision remision : remisiones) {
            if (remision == null) {
                continue;
            }
            NotaVenta nota = obtenerNotaVentaEnPlanta(remision.getNotaVentaId(), plantaId);
            if (nota != null) {
                filtradas.add(remision);
            }
        }
        return filtradas;
    }

    private Concreteras obtenerConcreteraPorId(int plantaId) {
        try {
            List<Concreteras> lista = concreterasDAO.listarConcreteras();
            if (lista == null) return null;
            for (Concreteras c : lista) {
                if (c != null && c.getId() == plantaId) return c;
            }
        } catch (Exception ignore) {
        }
        return null;
    }

    private Map<String, String> construirDatosFiscales(Map<String, Object> payload, Cliente cliente, Concreteras planta) {
        Map<String, String> f = new LinkedHashMap<>();
        f.put("emisorRfc", leerConfigLocal("CFDI_EMISOR_RFC", "AAA010101AAA"));
        f.put("emisorNombre", leerConfigLocal("CFDI_EMISOR_NOMBRE", planta != null && planta.getNombre() != null && !planta.getNombre().trim().isEmpty() ? planta.getNombre() : "SASVK S.A DE C.V"));
        f.put("emisorRegimen", leerConfigLocal("CFDI_EMISOR_REGIMEN", "601"));
        f.put("lugarExpedicion", leerConfigLocal("CFDI_LUGAR_EXPEDICION", "64000"));

        String receptorRfc = payload != null && payload.get("receptorRfc") != null ? String.valueOf(payload.get("receptorRfc")) : null;
        String receptorNombre = payload != null && payload.get("receptorNombre") != null ? String.valueOf(payload.get("receptorNombre")) : null;
        String receptorRegimen = payload != null && payload.get("receptorRegimen") != null ? String.valueOf(payload.get("receptorRegimen")) : "616";
        String usoCfdi = payload != null && payload.get("usoCFDI") != null ? String.valueOf(payload.get("usoCFDI")) : "G03";
        String cpReceptor = payload != null && payload.get("domicilioFiscalReceptor") != null ? String.valueOf(payload.get("domicilioFiscalReceptor")) : leerConfigLocal("CFDI_CP_RECEPTOR_DEFAULT", "64000");

        if (receptorRfc == null || receptorRfc.trim().isEmpty()) {
            receptorRfc = leerConfigLocal("CFDI_RECEPTOR_RFC_DEFAULT", "XAXX010101000");
        }
        if (receptorNombre == null || receptorNombre.trim().isEmpty()) {
            receptorNombre = cliente != null && cliente.getNombre() != null ? cliente.getNombre() : "PUBLICO EN GENERAL";
        }
        f.put("receptorRfc", receptorRfc.trim().toUpperCase(Locale.ROOT));
        f.put("receptorNombre", receptorNombre.trim());
        f.put("receptorRegimen", receptorRegimen.trim().isEmpty() ? "616" : receptorRegimen.trim());
        f.put("usoCFDI", usoCfdi.trim().isEmpty() ? "G03" : usoCfdi.trim());
        f.put("domicilioFiscalReceptor", cpReceptor.trim().isEmpty() ? "64000" : cpReceptor.trim());
        f.put("metodoPago", payload != null && payload.get("metodoPago") != null ? String.valueOf(payload.get("metodoPago")) : "PUE");
        f.put("formaPago", payload != null && payload.get("formaPago") != null ? String.valueOf(payload.get("formaPago")) : "03");
        return f;
    }

    private String construirCfdi40Xml(NotaVenta nota, Map<String, String> f) throws Exception {
        String formula = escapeXml(obtenerNombreFormulaNota(nota));
        double volumen = resolverVolumenParaPdf(nota);
        if (volumen <= 0) volumen = 1.0;
        BigDecimal subtotal = BigDecimal.valueOf(nota.getTotal()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal iva = subtotal.multiply(new BigDecimal("0.16")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(iva).setScale(2, RoundingMode.HALF_UP);

        String fecha = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").format(new java.util.Date());
        String serie = leerConfigLocal("CFDI_SERIE", "SASVK");
        String folio = String.valueOf(100000 + nota.getId());
        String cadenaOriginal = "||4.0|" + serie + "|" + folio + "|" + fecha + "|" + total.toPlainString() + "||";
        String sello = base64Sha256(cadenaOriginal);

        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
        sb.append("<cfdi:Comprobante xmlns:cfdi=\"http://www.sat.gob.mx/cfd/4\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" ");
        sb.append("xsi:schemaLocation=\"http://www.sat.gob.mx/cfd/4 http://www.sat.gob.mx/sitio_internet/cfd/4/cfdv40.xsd\" ");
        sb.append("Version=\"4.0\" Serie=\"").append(escapeXml(serie)).append("\" Folio=\"").append(escapeXml(folio)).append("\" ");
        sb.append("Fecha=\"").append(fecha).append("\" Sello=\"").append(sello).append("\" NoCertificado=\"").append(escapeXml(leerConfigLocal("CFDI_NO_CERTIFICADO", "00001000000504465028"))).append("\" ");
        sb.append("Certificado=\"\" SubTotal=\"").append(subtotal.toPlainString()).append("\" Moneda=\"MXN\" ");
        sb.append("Total=\"").append(total.toPlainString()).append("\" TipoDeComprobante=\"I\" Exportacion=\"01\" ");
        sb.append("MetodoPago=\"").append(escapeXml(f.get("metodoPago"))).append("\" FormaPago=\"").append(escapeXml(f.get("formaPago"))).append("\" ");
        sb.append("LugarExpedicion=\"").append(escapeXml(f.get("lugarExpedicion"))).append("\">");

        sb.append("<cfdi:Emisor Rfc=\"").append(escapeXml(f.get("emisorRfc"))).append("\" Nombre=\"").append(escapeXml(f.get("emisorNombre"))).append("\" RegimenFiscal=\"").append(escapeXml(f.get("emisorRegimen"))).append("\"/>");
        sb.append("<cfdi:Receptor Rfc=\"").append(escapeXml(f.get("receptorRfc"))).append("\" Nombre=\"").append(escapeXml(f.get("receptorNombre"))).append("\" DomicilioFiscalReceptor=\"").append(escapeXml(f.get("domicilioFiscalReceptor"))).append("\" RegimenFiscalReceptor=\"").append(escapeXml(f.get("receptorRegimen"))).append("\" UsoCFDI=\"").append(escapeXml(f.get("usoCFDI"))).append("\"/>");
        sb.append("<cfdi:Conceptos>");
        sb.append("<cfdi:Concepto ClaveProdServ=\"30111600\" NoIdentificacion=\"NOTA-").append(nota.getId()).append("\" Cantidad=\"").append(String.format(Locale.US, "%.3f", volumen)).append("\" ClaveUnidad=\"M3\" Unidad=\"M3\" ");
        sb.append("Descripcion=\"").append(formula.isEmpty() ? "Concreto premezclado" : formula).append("\" ValorUnitario=\"").append(subtotal.toPlainString()).append("\" Importe=\"").append(subtotal.toPlainString()).append("\" ObjetoImp=\"02\">");
        sb.append("<cfdi:Impuestos><cfdi:Traslados><cfdi:Traslado Base=\"").append(subtotal.toPlainString()).append("\" Impuesto=\"002\" TipoFactor=\"Tasa\" TasaOCuota=\"0.160000\" Importe=\"").append(iva.toPlainString()).append("\"/></cfdi:Traslados></cfdi:Impuestos>");
        sb.append("</cfdi:Concepto>");
        sb.append("</cfdi:Conceptos>");
        sb.append("<cfdi:Impuestos TotalImpuestosTrasladados=\"").append(iva.toPlainString()).append("\"><cfdi:Traslados><cfdi:Traslado Base=\"").append(subtotal.toPlainString()).append("\" Impuesto=\"002\" TipoFactor=\"Tasa\" TasaOCuota=\"0.160000\" Importe=\"").append(iva.toPlainString()).append("\"/></cfdi:Traslados></cfdi:Impuestos>");
        sb.append("<!-- CadenaOriginal: ").append(escapeXml(cadenaOriginal)).append(" -->");
        sb.append("</cfdi:Comprobante>");
        return sb.toString();
    }

    private Map<String, Object> validarXmlCfdi40(String xml, HttpSession session) throws Exception {
        Map<String, Object> out = new LinkedHashMap<>();
        List<String> errores = new ArrayList<>();
        List<String> avisos = new ArrayList<>();
        javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        try {
            dbf.newDocumentBuilder().parse(new org.xml.sax.InputSource(new StringReader(xml)));
            out.put("xmlBienFormado", true);
        } catch (Exception ex) {
            out.put("xmlBienFormado", false);
            errores.add("XML mal formado: " + ex.getMessage());
        }

        String[] requeridos = new String[]{"Version=\"4.0\"", "cfdi:Emisor", "cfdi:Receptor", "cfdi:Concepto", "cfdi:Impuestos", "Total="};
        for (String req : requeridos) {
            if (!xml.contains(req)) errores.add("Falta elemento/atributo requerido: " + req);
        }

        boolean xsdOk = false;
        String xsdUsado = "validacion estructural";
        try {
            ServletContext sc = session.getServletContext();
            String xsdPath = sc != null ? sc.getRealPath("/resources/cfdi/cfdv40-lite.xsd") : null;
            if (xsdPath != null) {
                Path xsd = Paths.get(xsdPath);
                if (Files.exists(xsd)) {
                    SchemaFactory sf = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
                    Schema schema = sf.newSchema(xsd.toFile());
                    Validator validator = schema.newValidator();
                    validator.validate(new StreamSource(new StringReader(xml)));
                    xsdOk = true;
                    xsdUsado = "cfdv40-lite.xsd";
                } else {
                    avisos.add("No se encontro XSD local, se aplico validacion estructural.");
                }
            }
        } catch (Exception ex) {
            errores.add("Validacion XSD: " + ex.getMessage());
        }
        if (!xsdOk && errores.isEmpty()) {
            xsdOk = true;
        }
        out.put("xsdValido", xsdOk);
        out.put("xsdUsado", xsdUsado);
        out.put("errores", errores);
        out.put("avisos", avisos);
        out.put("mensaje", errores.isEmpty() ? "CFDI listo para timbrar" : "CFDI con observaciones");
        return out;
    }

    private Path guardarXmlCfdi(int notaId, String xml, boolean timbrado) throws Exception {
        Path base = resolverDirectorioCfdi();
        if (!Files.exists(base)) Files.createDirectories(base);
        String stamp = new java.text.SimpleDateFormat("yyyyMMdd_HHmmss").format(new java.util.Date());
        String name = (timbrado ? "cfdi_timbrado_" : "cfdi_pendiente_") + notaId + "_" + stamp + ".xml";
        Path full = base.resolve(name);
        Files.write(full, xml.getBytes(StandardCharsets.UTF_8));
        return full;
    }

    private Path buscarXmlCfdi(int notaId, boolean timbrado) {
        try {
            Path base = resolverDirectorioCfdi();
            if (!Files.exists(base)) return null;
            String pref = timbrado ? "cfdi_timbrado_" : "cfdi_pendiente_";
            try (java.util.stream.Stream<Path> stream = Files.list(base)) {
                return stream
                        .filter(p -> p.getFileName().toString().startsWith(pref + notaId + "_"))
                        .sorted((a, b) -> b.getFileName().toString().compareTo(a.getFileName().toString()))
                        .findFirst()
                        .orElse(null);
            }
        } catch (Exception ex) {
            return null;
        }
    }

    private Path resolverDirectorioCfdi() {
        String custom = leerConfigLocal("CFDI_STORAGE_DIR", "");
        if (custom != null && !custom.trim().isEmpty()) {
            return Paths.get(custom.trim());
        }
        return Paths.get(System.getProperty("user.home"), "sasvk_cfdi");
    }

    private String extraerUuidTimbrado(String xml) {
        if (xml == null) return null;
        Pattern p1 = Pattern.compile("UUID\\s*=\\s*\"([A-Fa-f0-9\\-]{36})\"");
        Matcher m1 = p1.matcher(xml);
        if (m1.find()) return m1.group(1).toUpperCase(Locale.ROOT);
        Pattern p2 = Pattern.compile("([A-Fa-f0-9]{8}-[A-Fa-f0-9]{4}-[A-Fa-f0-9]{4}-[A-Fa-f0-9]{4}-[A-Fa-f0-9]{12})");
        Matcher m2 = p2.matcher(xml);
        if (m2.find()) return m2.group(1).toUpperCase(Locale.ROOT);
        return null;
    }

    private void actualizarEstadoNotaCfdi(int notaId, String estadoVenta, String estatus) {
        String sql = "UPDATE notas_ventas SET estado_venta = ?, estatus = ? WHERE id = ?";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estadoVenta);
            ps.setString(2, estatus);
            ps.setInt(3, notaId);
            ps.executeUpdate();
        } catch (Exception ex) {
            System.err.println("No se pudo actualizar estado CFDI nota " + notaId + ": " + ex.getMessage());
        }
    }

    private void registrarEventoCfdi(int notaId, String tipoEvento, String uuid, String estatus, String mensaje) {
        String sql = "INSERT INTO cfdi_eventos (nota_venta_id, tipo_evento, uuid, estatus, mensaje, fecha_evento) VALUES (?, ?, ?, ?, ?, NOW())";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, notaId);
            ps.setString(2, tipoEvento);
            ps.setString(3, uuid);
            ps.setString(4, estatus);
            ps.setString(5, mensaje);
            ps.executeUpdate();
        } catch (Exception ex) {
            System.err.println("No se pudo registrar evento CFDI: " + ex.getMessage());
        }
    }

    private String escapeXml(String in) {
        if (in == null) return "";
        return in.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    private String base64Sha256(String txt) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hash = md.digest((txt != null ? txt : "").getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(hash);
    }

    private String leerConfigLocal(String key, String def) {
        String v = System.getenv(key);
        if (v == null || v.trim().isEmpty()) v = System.getProperty(key);
        return (v == null || v.trim().isEmpty()) ? def : v.trim();
    }
    // ==================== MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â°TODOS UTILITARIOS ====================
    /**
     * MÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â°TODO DE VALIDACIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN DE SESIÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â¦ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦ÃƒÂ¢Ã¢â€šÂ¬Ã…â€œN Y ROLES Valida que el usuario tenga sesiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n
     * activa y el rol requerido
     *
     * @param session SesiÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â³n HTTP del usuario
     * @param rolRequerido Rol(es) requerido(s) - puede incluir mÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Âºltiples roles
     * separados por coma
     * @return true si el usuario tiene permisos, false en caso contrario
     */
    private boolean validarSesionYRol(HttpSession session, String rolRequerido) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return false;
        }
        if ("ADMIN".equalsIgnoreCase(usuario.getRol())) {
            return true;
        }
        String[] rolesPermitidos = rolRequerido.split(",");
        for (String rol : rolesPermitidos) {
            if (usuario.getRol().equalsIgnoreCase(rol.trim())) {
                return true;
            }
        }
        return false;
    }
}










