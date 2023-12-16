package main.java.app.hgm.product;

import java.util.List;
import main.java.app.hgm.chapter.ChapterVO;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

@Service
public class ProductSvc implements ProductMapper {

	@Autowired
	private SqlSessionTemplate sqlSession;

	/* 장바구니 목록 */
	public List<ProductVO> selCartList(ProductVO productVO) {
		return this.sqlSession.selectList("selCartList", productVO);
	}

	/* 장바구니 추가 */
	public int cartInsert(ProductVO cartvo) {
		String prdtype = cartvo.getPrdtype();

		System.out.println("prdtype=" + prdtype);

		if ("L".equals(prdtype))
			this.sqlSession.insert("insertCartL", cartvo);
		else if ("P".equals(prdtype))
			this.sqlSession.insert("insertCart", cartvo);
		else if ("T".equals(prdtype)) {
			this.sqlSession.insert("insertCartT", cartvo);
		}
		return 0;
	}

	/* 강좌 상세 판매 용 페이지 */
	public ProductVO selectlecDetail(String leccode) {
		return (ProductVO) this.sqlSession.selectOne("selLectureDetail", leccode);
	}

	/* 교재, 첨삭 상세 보기 */
	public ProductVO selectprdDetail(String prdcode) {
		return (ProductVO) this.sqlSession.selectOne("selPrdetail", prdcode);
	}

	public ProductVO selecttestDetail(String testcode) {
		return (ProductVO) this.sqlSession.selectOne("selTestdetail", testcode);
	}

	public List<ChapterVO> selChapterList(String leccode) {
		return this.sqlSession.selectList("selChapterList", leccode);
	}

	public List<ProductVO> selBookSellList(ProductExample example) {
		return this.sqlSession.selectList("selBookSellList", example);
	}

	public ProductVO selBookSellOne(String sn) {
		return (ProductVO) this.sqlSession.selectOne("selBookSellOne", sn);
	}

	public List<ProductVO> selBkList(ProductExample example) {
		return this.sqlSession.selectList("selectByExampleProduct", example);
	}

	public List<ProductVO> selectByExample(ProductExample example) {
		return this.sqlSession.selectList("selectByExampleProduct", example);
	}

	public ProductVO selectBook(String sn) {
		return (ProductVO) this.sqlSession.selectOne("selectByPrimaryKeyProduct", sn);
	}

	public List<ProductVO> selOrderList(ProductVO productVO) {
		return this.sqlSession.selectList("selOrderList", productVO);
	}

	public int cartDelete(ProductVO cartvo) {
		this.sqlSession.insert("deleteCart", cartvo);
		return 0;
	}

	public int cartQa(ProductVO cartvo) {
		this.sqlSession.update("qaCart", cartvo);
		return 0;
	}

	public int orderInsert(ProductVO cartvo) {
		this.sqlSession.insert("insertCheckout", cartvo);
		return 1;
	}

	public int payInsert(OrderVO orderVO) {
		this.sqlSession.insert("insertOrder", orderVO);
		this.sqlSession.insert("insertLectureConfirm", orderVO);
		return 1;
	}

	public void insLecReq(OrderVO orderVO) {

		this.sqlSession.insert("insertLectureConfirm", orderVO);

	}

	public void insTestReq(OrderVO orderVO) {

		this.sqlSession.insert("insTestReq", orderVO);

	}

	public int insertOrdertmp(OrderVO orderVO) {
		this.sqlSession.delete("deleteOrdertmp", orderVO);
		this.sqlSession.insert("insertOrdertmp", orderVO);
		return 1;
	}

	public void payInserthj1(OrderVO orderVO) {
		this.sqlSession.insert("insertOrder", orderVO);

	}

	public String getorderidHj(String orderid) {

		return sqlSession.selectOne("getorderidHj", orderid);

	}

	public void payInserthj2(OrderVO orderVO) {

		this.sqlSession.insert("insertLectureConfirm", orderVO);

	}

	public int cartCheck(ProductVO cartvo) {
		return ((Integer) this.sqlSession.selectOne("cartCheck", cartvo)).intValue();
	}

	public ProductVO selectByPrimaryKey(Integer sn) {
		return (ProductVO) this.sqlSession.selectOne("", sn);
	}

	public int deleteByExample(ProductExample example) {
		return 0;
	}

	public int deleteByPrimaryKey(Integer sn) {
		return 0;
	}

	public int insert(ProductVO record) {
		this.sqlSession.insert("insertProduct", record);
		return 0;
	}

	public int insertSelective(ProductVO record) {
		return 0;
	}

	public int countByExample(ProductExample example) {
		return ((Integer) this.sqlSession.selectOne("countByExampleProduct", example)).intValue();
	}

	public int countByExample2(ProductExample example) {
		return ((Integer) this.sqlSession.selectOne("countByExampleBasket", example)).intValue();
	}

	public int updateByExampleSelective(ProductVO record, ProductExample example) {
		return 0;
	}

	public int updateByExample(ProductVO record, ProductExample example) {
		return 0;
	}

	public int updateByPrimaryKeySelective(ProductVO record) {
		return 0;
	}

	public int updateByPrimaryKey(ProductVO record) {
		return 0;
	}

	public int update(ProductVO record) {
		this.sqlSession.update("updateProduct", record);
		return 0;
	}

	public int delete(ProductVO record) {
		this.sqlSession.delete("deleteProduct", record);
		return 0;
	}
}